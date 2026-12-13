package com.cuncung.billing.infrastructure.persistence;

import com.cuncung.billing.domain.ExpenseCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, Long> {

  List<ExpenseCategory> findByActiveTrueOrderByNameAsc();

  boolean existsByNameIgnoreCase(String name);
}
