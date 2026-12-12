
package Fintrack.service;

import Fintrack.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    private final TransactionRepository transactionRepository;

    public AnalyticsService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Map<String, Object> getMonthlyAnalytics(
            Long userId, String month) {

        YearMonth yearMonth = YearMonth.parse(month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        BigDecimal income = transactionRepository.getMonthlyIncome(
                userId, startDate, endDate);

        BigDecimal expense = transactionRepository.getMonthlyExpense(
                userId, startDate, endDate);

        BigDecimal savings = income.subtract(expense);

        BigDecimal savingsPercentage = BigDecimal.ZERO;

        if (income.compareTo(BigDecimal.ZERO) > 0) {
            savingsPercentage = savings
                    .multiply(BigDecimal.valueOf(100))
                    .divide(income, 2, RoundingMode.HALF_UP);
        }

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("month", month);
        result.put("totalIncome", income);
        result.put("totalExpense", expense);
        result.put("savings", savings);
        result.put("savingsPercentage", savingsPercentage);

        return result;
    }

public List<Map<String, Object>> getCategoryAnalytics(
        Long userId, String month) {

    YearMonth yearMonth = YearMonth.parse(month);

    LocalDate startDate = yearMonth.atDay(1);
    LocalDate endDate = yearMonth.atEndOfMonth();

    List<Object[]> results =
            transactionRepository.getExpenseByCategory(
                    userId, startDate, endDate
            );

    List<Map<String, Object>> categories = new ArrayList<>();

    for (Object[] row : results) {

        Map<String, Object> category = new LinkedHashMap<>();

        category.put("category", row[0]);
        category.put("amount", row[1]);

        categories.add(category);
    }

    return categories;
}

}
