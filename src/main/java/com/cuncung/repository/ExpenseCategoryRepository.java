package com.cuncung.repository;

import com.cuncung.entity.ExpenseCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng expense_categories.
 */
public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, Long> {

    List<ExpenseCategory> findByActiveTrueOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}

