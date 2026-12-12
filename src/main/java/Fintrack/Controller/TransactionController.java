
package Fintrack.controller;

import Fintrack.entity.Transaction;
import Fintrack.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    // Get all transactions
    @GetMapping
    public List<Transaction> getAll() {
        return service.getAll();
    }

    // Add transaction
    @PostMapping
    public Transaction add(@RequestBody Transaction transaction) {
        return service.save(transaction);
    }

    // Delete transaction
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "Transaction deleted";
    }

    // Update transaction
    @PutMapping("/{id}")
    public Transaction update(
            @PathVariable Long id,
            @RequestBody Transaction transaction) {

        return service.update(id, transaction);
    }

    // Dashboard summary
    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        return service.getSummary();
    }
}
