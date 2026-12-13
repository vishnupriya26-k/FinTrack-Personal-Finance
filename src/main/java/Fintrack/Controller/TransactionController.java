
package Fintrack.controller;

import Fintrack.entity.Transaction;
import Fintrack.service.TransactionService;

import jakarta.servlet.http.HttpSession;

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

    // Get logged-in user's ID from session
    private Long getUserId(HttpSession session) {

        Long userId = (Long) session.getAttribute("USER_ID");

        if (userId == null) {
            throw new RuntimeException("Please login first");
        }

        return userId;
    }

    // Get user's transactions
    @GetMapping
    public List<Transaction> getAll(HttpSession session) {

        return service.getAll(getUserId(session));
    }

    // Add transaction
    @PostMapping
    public Transaction add(
            @RequestBody Transaction transaction,
            HttpSession session) {

        return service.save(transaction, getUserId(session));
    }

    // Delete transaction
    @DeleteMapping("/{id}")
    public String delete(
            @PathVariable Long id,
            HttpSession session) {

        service.delete(id, getUserId(session));

        return "Transaction deleted";
    }

    // Update transaction
    @PutMapping("/{id}")
    public Transaction update(
            @PathVariable Long id,
            @RequestBody Transaction transaction,
            HttpSession session) {

        return service.update(
                id,
                transaction,
                getUserId(session)
        );
    }

    // Dashboard summary
    @GetMapping("/summary")
    public Map<String, Object> getSummary(HttpSession session) {

        return service.getSummary(getUserId(session));
    }
}
