
package Fintrack.controller;

import Fintrack.entity.Budget;
import Fintrack.entity.User;
import Fintrack.repository.BudgetRepository;
import Fintrack.repository.TransactionRepository;
import Fintrack.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public BudgetController(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository) {

        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    private Long getUserId(HttpSession session) {
        Long userId = (Long) session.getAttribute("USER_ID");

        if (userId == null) {
            throw new RuntimeException("Please login first");
        }

        return userId;
    }

    @GetMapping
    public List<Budget> getAll(HttpSession session) {
        Long userId = getUserId(session);
        return budgetRepository.findByUserId(userId);
    }

    @PostMapping
    public Budget add(
            @RequestBody Budget budget,
            HttpSession session) {

        Long userId = getUserId(session);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        budget.setUser(user);

        return budgetRepository.save(budget);
    }

    @DeleteMapping("/{id}")
    public String delete(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = getUserId(session);

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Budget not found"));

        if (budget.getUser() == null ||
                !budget.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized budget access");
        }

        budgetRepository.delete(budget);

        return "Budget deleted successfully";
    }

    @GetMapping("/analytics")
    public List<Map<String, Object>> getBudgetAnalytics(
            @RequestParam String month,
            HttpSession session) {

        Long userId = getUserId(session);

        LocalDate startDate = LocalDate.parse(month + "-01");

        LocalDate endDate = startDate.withDayOfMonth(
                startDate.lengthOfMonth());

        List<Budget> budgets =
                budgetRepository.findByUserIdAndMonth(userId, month);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Budget budget : budgets) {

            Long categoryId = budget.getCategory().getId();

            BigDecimal spent =
                    transactionRepository.getCategoryExpense(
                            userId,
                            categoryId,
                            startDate,
                            endDate
                    );

            BigDecimal budgetAmount = budget.getAmount();

            BigDecimal remaining = budgetAmount.subtract(spent);

            double percentage =
                    budgetAmount.compareTo(BigDecimal.ZERO) > 0
                    ? spent.multiply(BigDecimal.valueOf(100))
                            .divide(
                                    budgetAmount,
                                    2,
                                    java.math.RoundingMode.HALF_UP
                            ).doubleValue()
                    : 0;

            Map<String, Object> item = new HashMap<>();

            item.put("budgetId", budget.getId());
            item.put("category", budget.getCategory().getName());
            item.put("budgetAmount", budgetAmount);
            item.put("spent", spent);
            item.put("remaining", remaining);
            item.put("percentage", percentage);

            if (percentage >= 100) {
                item.put("status", "EXCEEDED");
            } else if (percentage >= 80) {
                item.put("status", "WARNING");
            } else {
                item.put("status", "GOOD");
            }

            result.add(item);
        }

        return result;
    }
}
