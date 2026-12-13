package com.cuncung.billing.application;

import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExpenseManagementService {
  private final ExpenseRepository expenses;
  private final ExpenseCategoryRepository categories;
  private final UserRepository users;
  private final AuditService audit;

  @Transactional
  public void create(
      Long categoryId, String title, BigDecimal amount, LocalDate date, String note, Long actor) {
    if (title == null
        || title.isBlank()
        || title.length() > 200
        || amount == null
        || amount.signum() <= 0
        || note != null && note.length() > 500)
      throw new BusinessException("Thông tin khoản chi không hợp lệ.");
    Expense expense = new Expense();
    expense.setCategory(categories.findById(categoryId).orElseThrow());
    expense.setTitle(title.trim());
    expense.setAmount(amount);
    expense.setExpenseDate(date);
    expense.setNote(note);
    expense.setCreatedBy(users.findById(actor).orElseThrow());
    expenses.save(expense);
    audit.record("EXPENSE_CREATED", "Expense", expense.getId(), title);
  }

  @Transactional
  public void category(String name, String description) {
    if (name == null || name.isBlank() || name.length() > 100)
      throw new BusinessException("Tên danh mục không hợp lệ.");
    ExpenseCategory category = new ExpenseCategory();
    category.setName(name.trim());
    category.setDescription(description);
    categories.save(category);
    audit.record("EXPENSE_CATEGORY_CREATED", "ExpenseCategory", category.getId(), name);
  }

  @Transactional
  public void delete(Long id) {
    expenses.deleteById(id);
    audit.record("EXPENSE_DELETED", "Expense", id, null);
  }
}
