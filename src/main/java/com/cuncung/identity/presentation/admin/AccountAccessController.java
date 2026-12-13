package com.cuncung.identity.presentation.admin;

import com.cuncung.identity.application.AccountAccessService;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users/{id}/access")
@RequiredArgsConstructor
public class AccountAccessController {
  private final AccountAccessService access;
  private final UserRepository users;

  @GetMapping
  public String page(@PathVariable Long id, Model model) {
    model.addAttribute("account", users.findById(id).orElseThrow());
    return "admin/account-access";
  }

  @PostMapping
  public String restore(
      @PathVariable Long id,
      @RequestParam String email,
      @RequestParam String password,
      @RequestParam String confirmation,
      @RequestParam String reason,
      RedirectAttributes flash) {
    try {
      access.restoreAtDesk(id, email, password, confirmation, reason);
      flash.addFlashAttribute(
          "successMessage",
          "Đã cấp lại quyền đăng nhập. Bàn giao mật khẩu trực tiếp cho chủ tài khoản.");
      return "redirect:/admin/users";
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
      return "redirect:/admin/users/" + id + "/access";
    }
  }
}
