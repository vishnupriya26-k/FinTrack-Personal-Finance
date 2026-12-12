
package Fintrack.service;

import Fintrack.entity.Transaction;
import Fintrack.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    // Get all transactions
    public List<Transaction> getAll() {
        return repository.findAll();
    }

    // Add transaction
    public Transaction save(Transaction transaction) {
        return repository.save(transaction);
    }

    // Delete transaction
    public void delete(Long id) {
        repository.deleteById(id);
    }

    // Update transaction
    public Transaction update(Long id, Transaction updated) {

        Transaction existing = repository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Transaction not found"));

        existing.setTitle(updated.getTitle());
        existing.setAmount(updated.getAmount());
        existing.setType(updated.getType());
        existing.setDate(updated.getDate());
        existing.setDescription(updated.getDescription());

        return repository.save(existing);
    }

    // Calculate dashboard summary
    public Map<String, Object> getSummary() {

        BigDecimal income =
            repository.sumAmountByType("INCOME");

        BigDecimal expense =
            repository.sumAmountByType("EXPENSE");

        Map<String, Object> summary = new HashMap<>();

        summary.put("totalIncome", income);
        summary.put("totalExpense", expense);
        summary.put("balance", income.subtract(expense));

        return summary;
    }
}
