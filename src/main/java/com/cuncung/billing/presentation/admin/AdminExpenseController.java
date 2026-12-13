package com.cuncung.billing.presentation.admin;

import com.cuncung.billing.infrastructure.persistence.ExpenseCategoryRepository;
import com.cuncung.billing.infrastructure.persistence.ExpenseRepository;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/expenses")
@RequiredArgsConstructor
public class AdminExpenseController {

  private final ExpenseRepository expenseRepository;
  private final ExpenseCategoryRepository expenseCategoryRepository;
  private final CurrentUser currentUser;
  private final Clock clock;
  private final com.cuncung.billing.application.ExpenseManagementService management;

  @GetMapping
  public String listExpenses(Model model) {
    model.addAttribute("expenses", expenseRepository.findAllByOrderByExpenseDateDescIdDesc());
    model.addAttribute("categories", expenseCategoryRepository.findAll());
    model.addAttribute("today", LocalDate.now(clock));
    return "admin/expenses";
  }

  @PostMapping
  public String createExpense(
      @RequestParam("categoryId") Long categoryId,
      @RequestParam("title") String title,
      @RequestParam("amount") BigDecimal amount,
      @RequestParam("expenseDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate expenseDate,
      @RequestParam(name = "note", required = false) String note,
      RedirectAttributes redirectAttributes) {
    try {
      management.create(categoryId, title, amount, expenseDate, note, currentUser.requireUserId());
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khoản chi.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/expenses";
  }

  @PostMapping("/categories")
  public String createExpenseCategory(
      @RequestParam("name") String name,
      @RequestParam(name = "description", required = false) String description,
      RedirectAttributes redirectAttributes) {
    try {
      management.category(name, description);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khoản chi.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/expenses";
  }

  @PostMapping("/{id}/delete")
  public String deleteExpense(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      management.delete(id);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khoản chi.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/expenses";
  }
}
