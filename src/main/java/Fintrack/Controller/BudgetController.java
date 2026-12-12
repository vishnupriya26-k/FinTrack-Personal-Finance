
package Fintrack.controller;

import Fintrack.entity.Budget;
import Fintrack.repository.BudgetRepository;
import Fintrack.repository.TransactionRepository;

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

    public BudgetController(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository) {

        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping
    public List<Budget> getAll() {
        return budgetRepository.findAll();
    }

    @PostMapping
    public Budget add(@RequestBody Budget budget) {
        return budgetRepository.save(budget);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        budgetRepository.deleteById(id);
        return "Budget deleted successfully";
    }

    @GetMapping("/analytics")
    public List<Map<String, Object>> getBudgetAnalytics(
            @RequestParam String month) {

        LocalDate startDate = LocalDate.parse(month + "-01");
        LocalDate endDate = startDate.withDayOfMonth(
                startDate.lengthOfMonth());

        List<Budget> budgets = budgetRepository.findByMonth(month);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Budget budget : budgets) {

            Long categoryId = budget.getCategory().getId();

            BigDecimal spent = transactionRepository.getCategoryExpense(
                    categoryId, startDate, endDate);

            BigDecimal budgetAmount = budget.getAmount();

            BigDecimal remaining = budgetAmount.subtract(spent);

            double percentage = budgetAmount.compareTo(BigDecimal.ZERO) > 0
                    ? spent.multiply(BigDecimal.valueOf(100))
                            .divide(budgetAmount, 2,
                                    java.math.RoundingMode.HALF_UP)
                            .doubleValue()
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
