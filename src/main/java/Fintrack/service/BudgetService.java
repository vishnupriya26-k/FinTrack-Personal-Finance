
package Fintrack.service;

import Fintrack.entity.Budget;
import Fintrack.repository.BudgetRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BudgetService {
    private final BudgetRepository repository;

    public BudgetService(BudgetRepository repository) {
        this.repository = repository;
    }

    public List<Budget> getAll() {
        return repository.findAll();
    }

    public Budget save(Budget budget) {
        return repository.save(budget);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
