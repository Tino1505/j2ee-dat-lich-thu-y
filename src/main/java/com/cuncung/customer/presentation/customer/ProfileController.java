package com.cuncung.customer.presentation.customer;

import com.cuncung.commerce.infrastructure.persistence.OrderRepository;
import com.cuncung.customer.application.dto.request.ProfileUpdateRequest;
import com.cuncung.customer.domain.CustomerProfile;
import com.cuncung.customer.infrastructure.persistence.CustomerProfileRepository;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.identity.application.dto.request.PasswordChangeRequest;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
@RequiredArgsConstructor
public class ProfileController {

  private final CurrentUser currentUser;
  private final UserRepository userRepository;
  private final CustomerProfileRepository customerProfileRepository;
  private final PetRepository petRepository;
  private final AppointmentRepository appointmentRepository;
  private final OrderRepository orderRepository;
  private final PasswordEncoder passwordEncoder;
  private final com.cuncung.customer.application.ProfileService profileService;
  private final com.cuncung.identity.application.AuthService authService;

  @GetMapping("/profile")
  public String profilePage(Model model) {
    User user = currentUser.requireUser();
    CustomerProfile profile =
        customerProfileRepository.findByUser_Id(user.getId()).orElseGet(CustomerProfile::new);

    if (!model.containsAttribute("profileForm")) {
      ProfileUpdateRequest form = new ProfileUpdateRequest();
      form.setFullName(user.getFullName());
      form.setPhone(user.getPhone());
      form.setGender(profile.getGender());
      form.setDateOfBirth(profile.getDateOfBirth());
      form.setAddress(profile.getAddress());
      model.addAttribute("profileForm", form);
    }

    if (!model.containsAttribute("passwordForm")) {
      model.addAttribute("passwordForm", new PasswordChangeRequest());
    }

    populateCommonAttributes(model, user, profile);
    return "customer/profile";
  }

  @PostMapping("/profile")
  public String updateProfile(
      @Valid @ModelAttribute("profileForm") ProfileUpdateRequest form,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {

    User user = currentUser.requireUser();
    CustomerProfile profile =
        customerProfileRepository
            .findByUser_Id(user.getId())
            .orElseGet(
                () -> {
                  CustomerProfile cp = new CustomerProfile();
                  cp.setUser(user);
                  return cp;
                });

    if (bindingResult.hasErrors()) {
      model.addAttribute("passwordForm", new PasswordChangeRequest());
      populateCommonAttributes(model, user, profile);
      return "customer/profile";
    }

    try {
      boolean changed = profileService.updateCustomer(user.getId(), form);
      redirectAttributes.addFlashAttribute(
          "successMessage",
          changed
              ? "Đã cập nhật hồ sơ. Xác nhận lại số điện thoại mới tại quầy."
              : "Đã cập nhật hồ sơ.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/account/profile";
  }

  @PostMapping("/change-password")
  public String changePassword(
      @Valid @ModelAttribute("passwordForm") PasswordChangeRequest form,
      BindingResult bindingResult,
      jakarta.servlet.http.HttpSession session,
      RedirectAttributes redirectAttributes) {

    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "errorMessage", bindingResult.getAllErrors().getFirst().getDefaultMessage());
      return "redirect:/account/profile";
    }

    if (!Objects.equals(form.getNewPassword(), form.getConfirmPassword())) {
      redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu xác nhận chưa khớp.");
    } else {
      try {
        authService.changePassword(
            currentUser.requireUserId(), form.getCurrentPassword(), form.getNewPassword());
        session.invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();

        redirectAttributes.addFlashAttribute("successMessage", "Đã đổi mật khẩu.");
      } catch (com.cuncung.platform.error.BusinessException ex) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
      }
    }
    return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication()
            == null
        ? "redirect:/login?passwordChanged"
        : "redirect:/account/profile";
  }

  private void populateCommonAttributes(Model model, User user, CustomerProfile profile) {
    model.addAttribute("user", user);
    model.addAttribute("profile", profile);
    model.addAttribute(
        "pets", petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(user.getId()));
    model.addAttribute(
        "appointments", appointmentRepository.findByCustomer_IdOrderByStartAtDesc(user.getId()));
    model.addAttribute(
        "orders", orderRepository.findByCustomer_IdOrderByCreatedAtDesc(user.getId()));
  }
}
