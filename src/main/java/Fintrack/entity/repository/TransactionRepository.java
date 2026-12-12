
package Fintrack.repository;

import Fintrack.entity.Transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserId(Long userId);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.type = :type
    """)
    BigDecimal sumAmountByType(@Param("type") String type);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.type = 'EXPENSE'
        AND t.category.id = :categoryId
        AND t.date >= :startDate
        AND t.date <= :endDate
    """)
    BigDecimal getCategoryExpense(
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    boolean existsByUser_IdAndDateAndAmountAndTypeAndDescription(
            Long userId,
            LocalDate date,
            BigDecimal amount,
            String type,
            String description
    );

    // Monthly income
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type = 'INCOME'
        AND t.date BETWEEN :startDate AND :endDate
    """)
    BigDecimal getMonthlyIncome(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Monthly expenses
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type = 'EXPENSE'
        AND t.date BETWEEN :startDate AND :endDate
    """)
    BigDecimal getMonthlyExpense(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

@Query("""
    SELECT t.category.name, COALESCE(SUM(t.amount), 0)
    FROM Transaction t
    WHERE t.user.id = :userId
    AND t.type = 'EXPENSE'
    AND t.date BETWEEN :startDate AND :endDate
    AND t.category IS NOT NULL
    GROUP BY t.category.name
""")
List<Object[]> getExpenseByCategory(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
);

}

