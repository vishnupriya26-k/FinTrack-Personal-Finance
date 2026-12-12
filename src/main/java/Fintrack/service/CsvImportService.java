
package Fintrack.service;

import Fintrack.entity.Transaction;
import Fintrack.entity.User;
import Fintrack.repository.TransactionRepository;
import Fintrack.repository.UserRepository;
import Fintrack.entity.Category;
import Fintrack.repository.CategoryRepository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
public class CsvImportService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AutoCategoryService autoCategoryService;
    private final CategoryRepository categoryRepository;

  public CsvImportService(
        TransactionRepository transactionRepository,
        UserRepository userRepository,
        AutoCategoryService autoCategoryService,
        CategoryRepository categoryRepository) {

    this.transactionRepository = transactionRepository;
    this.userRepository = userRepository;
    this.autoCategoryService = autoCategoryService;
    this.categoryRepository = categoryRepository;
}
    public Map<String, Object> importCsv(
            MultipartFile file, Long userId) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a CSV file");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int imported = 0;
        int duplicates = 0;
        List<String> errors = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build();

        try (Reader reader = new InputStreamReader(
                    file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, format)) {

            Set<String> requiredHeaders = Set.of(
                    "Date", "Description", "Amount", "Type"
            );

            if (!parser.getHeaderMap().keySet().containsAll(requiredHeaders)) {
                throw new IllegalArgumentException(
                        "CSV must contain Date, Description, Amount and Type columns"
                );
            }

            for (CSVRecord record : parser) {
                try {
                    LocalDate date = LocalDate.parse(
                            record.get("Date").trim());

                    String description = record.get("Description").trim();

                    BigDecimal amount = new BigDecimal(
                            record.get("Amount").trim());

                    String type = record.get("Type")
                            .trim().toUpperCase(Locale.ROOT);

                    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                "Amount must be greater than zero");
                    }

                    if (!type.equals("INCOME") && !type.equals("EXPENSE")) {
                        throw new IllegalArgumentException(
                                "Type must be INCOME or EXPENSE");
                    }

                    if (description.isBlank()) {
                        throw new IllegalArgumentException(
                                "Description cannot be empty");
                    }

                    boolean exists =
                            transactionRepository
                            .existsByUser_IdAndDateAndAmountAndTypeAndDescription(
                                    userId, date, amount, type, description
                            );

                    if (exists) {
                        duplicates++;
                        continue;
                    }

                    Transaction transaction = new Transaction();

                    transaction.setTitle(description);
                    transaction.setDescription(description);
                    transaction.setAmount(amount);
                    transaction.setType(type);
                    transaction.setDate(date);
                    transaction.setUser(user);

// Automatically identify category
String categoryName = autoCategoryService.suggestCategory(
        description, type
);

// Find matching category for this user
Category category = categoryRepository
        .findByNameAndType(categoryName, type)
        .orElse(null);

transaction.setCategory(category);

transactionRepository.save(transaction);
                    imported++;

                } catch (Exception e) {
                    errors.add("Row " + record.getRecordNumber()
                            + ": " + e.getMessage());
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "CSV import completed");
        result.put("imported", imported);
        result.put("duplicatesSkipped", duplicates);
        result.put("errors", errors);

        return result;
    }
}
