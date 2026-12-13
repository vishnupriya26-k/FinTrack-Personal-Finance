
package Fintrack.service;

import Fintrack.entity.Transaction;
import Fintrack.entity.User;
import Fintrack.repository.TransactionRepository;
import Fintrack.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    // Get transactions belonging to a user
    public List<Transaction> getAll(Long userId) {
        return repository.findByUserId(userId);
    }

    // Add transaction and assign logged-in user
    public Transaction save(Transaction transaction, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        transaction.setUser(user);

        return repository.save(transaction);
    }

    // Delete only the user's own transaction
    public void delete(Long id, Long userId) {

        Transaction existing = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Transaction not found"));

        if (existing.getUser() == null ||
                !existing.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized transaction access");
        }

        repository.delete(existing);
    }

    // Update only the user's own transaction
    public Transaction update(
            Long id,
            Transaction updated,
            Long userId) {

        Transaction existing = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Transaction not found"));

        if (existing.getUser() == null ||
                !existing.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized transaction access");
        }

        existing.setTitle(updated.getTitle());
        existing.setAmount(updated.getAmount());
        existing.setType(updated.getType());
        existing.setDate(updated.getDate());
        existing.setDescription(updated.getDescription());

        return repository.save(existing);
    }

    // Calculate dashboard summary for one user
    public Map<String, Object> getSummary(Long userId) {

        BigDecimal income =
                repository.sumAmountByType(userId, "INCOME");

        BigDecimal expense =
                repository.sumAmountByType(userId, "EXPENSE");

        Map<String, Object> summary = new HashMap<>();

        summary.put("totalIncome", income);
        summary.put("totalExpense", expense);
        summary.put("balance", income.subtract(expense));

        return summary;
    }
}
