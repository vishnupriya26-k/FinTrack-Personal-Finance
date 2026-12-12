
package Fintrack.repository;

import Fintrack.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserId(Long userId);

    List<Budget> findByMonth(String month);

    List<Budget> findByUserIdAndMonth(Long userId, String month);
}
