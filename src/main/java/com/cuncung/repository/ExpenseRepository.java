package com.cuncung.repository;

import com.cuncung.entity.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng expenses (chi phí vận hành).
 */
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @EntityGraph(attributePaths = {"category", "createdBy"})
    List<Expense> findAllByOrderByExpenseDateDescIdDesc();

    @EntityGraph(attributePaths = {"category", "createdBy"})
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(
            LocalDate fromDate, LocalDate toDate);

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0) FROM Expense e
            WHERE e.expenseDate >= :fromDate AND e.expenseDate <= :toDate
            """)
    BigDecimal sumExpensesBetween(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);
}

