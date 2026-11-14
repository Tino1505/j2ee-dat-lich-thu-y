package com.cuncung.controller.admin;

import com.cuncung.entity.Expense;
import com.cuncung.entity.ExpenseCategory;
import com.cuncung.entity.User;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.ExpenseCategoryRepository;
import com.cuncung.repository.ExpenseRepository;
import com.cuncung.security.CurrentUser;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Chi phí vận hành cửa hàng & phòng khám (/admin/expenses).
 */
@Controller
@RequestMapping("/admin/expenses")
@RequiredArgsConstructor
public class AdminExpenseController {

    private final ExpenseRepository expenseRepository;
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final CurrentUser currentUser;
    private final Clock clock;

    @GetMapping
    public String listExpenses(Model model) {
        model.addAttribute("expenses", expenseRepository.findAllByOrderByExpenseDateDescIdDesc());
        model.addAttribute("categories", expenseCategoryRepository.findAll());
        model.addAttribute("today", LocalDate.now(clock));
        return "admin/expenses";
    }

    @PostMapping
    @Transactional
    public String createExpense(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("title") String title,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("expenseDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expenseDate,
            @RequestParam(name = "note", required = false) String note,
            RedirectAttributes redirectAttributes) {

        User adminUser = currentUser.requireUser();
        ExpenseCategory category = expenseCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục chi phí."));

        Expense expense = new Expense();
        expense.setCategory(category);
        expense.setTitle(title.trim());
        expense.setAmount(amount);
        expense.setExpenseDate(expenseDate);
        expense.setNote(note != null && !note.isBlank() ? note.trim() : null);
        expense.setCreatedBy(adminUser);

        expenseRepository.save(expense);
        redirectAttributes.addFlashAttribute("successMessage", "Đã ghi nhận khoản chi '" + expense.getTitle() + "' thành công.");
        return "redirect:/admin/expenses";
    }

    @PostMapping("/categories")
    @Transactional
    public String createExpenseCategory(
            @RequestParam("name") String name,
            @RequestParam(name = "description", required = false) String description,
            RedirectAttributes redirectAttributes) {

        ExpenseCategory category = new ExpenseCategory();
        category.setName(name.trim());
        category.setDescription(description != null && !description.isBlank() ? description.trim() : null);
        category.setActive(true);
        expenseCategoryRepository.save(category);

        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm danh mục chi phí '" + category.getName() + "'.");
        return "redirect:/admin/expenses";
    }

    @PostMapping("/{id}/delete")
    @Transactional
    public String deleteExpense(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        expenseRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khoản chi phí.");
        return "redirect:/admin/expenses";
    }
}

