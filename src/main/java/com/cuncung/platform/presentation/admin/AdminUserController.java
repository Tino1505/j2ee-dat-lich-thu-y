package com.cuncung.platform.presentation.admin;

import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

  private final UserRepository userRepository;
  private final com.cuncung.identity.application.UserManagementService management;
  private final com.cuncung.identity.application.ContactVerificationService verification;
  private final DoctorProfileRepository doctorProfileRepository;
  private final AppointmentRepository appointmentRepository;
  private final Clock clock;

  @GetMapping
  public String listUsers(
      @RequestParam(name = "role", required = false) RoleName roleFilter,
      @RequestParam(name = "q", required = false) String keyword,
      @RequestParam(name = "page", defaultValue = "0") int page,
      Model model) {

    Page<User> userPage =
        userRepository.searchUsers(
            roleFilter,
            keyword,
            PageRequest.of(Math.max(0, page), 20, Sort.by(Sort.Direction.DESC, "createdAt")));

    model.addAttribute("userPage", userPage);
    model.addAttribute("roles", RoleName.values());
    model.addAttribute("selectedRole", roleFilter);
    model.addAttribute("keyword", keyword);
    return "admin/users";
  }

  @PostMapping("/{id}/toggle-enabled")
  public String toggleUserEnabled(@PathVariable Long id, RedirectAttributes flash) {
    try {
      management.toggle(id);
      flash.addFlashAttribute("successMessage", "Đã cập nhật quyền truy cập tài khoản.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/users";
  }

  @PostMapping("/{id}/verify-phone")
  public String verifyCustomerPhoneAtCounter(@PathVariable Long id, RedirectAttributes flash) {
    verification.verifyAtDesk(id, "Đã đối chiếu số liên hệ trực tiếp tại quầy");
    flash.addFlashAttribute("successMessage", "Đã xác nhận liên hệ.");
    return "redirect:/admin/users";
  }
}
