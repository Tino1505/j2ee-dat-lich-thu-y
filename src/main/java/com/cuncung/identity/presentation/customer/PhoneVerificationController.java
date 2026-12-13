package com.cuncung.identity.presentation.customer;

import com.cuncung.identity.application.PhoneVerificationService;
import com.cuncung.identity.application.dto.request.VerifyOtpRequest;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.platform.error.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account/verify-phone")
@RequiredArgsConstructor
public class PhoneVerificationController {

  private final CurrentUser currentUser;
  private final PhoneVerificationService phoneVerificationService;

  @GetMapping
  public String verifyPhonePage(Model model) {
    User user = currentUser.requireUser();
    model.addAttribute("user", user);

    if (!model.containsAttribute("verifyOtpRequest")) {
      model.addAttribute("verifyOtpRequest", new VerifyOtpRequest());
    }
    return "auth/verify-phone";
  }

  @PostMapping("/send")
  public String sendOtp(RedirectAttributes redirectAttributes) {
    Long userId = currentUser.requireUserId();
    try {
      phoneVerificationService.sendOtp(userId);
      redirectAttributes.addFlashAttribute(
          "successMessage", "Đã gửi yêu cầu xác nhận số điện thoại.");
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/account/verify-phone";
  }

  @PostMapping("/confirm")
  public String confirmOtp(
      @Valid @ModelAttribute("verifyOtpRequest") VerifyOtpRequest verifyOtpRequest,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {

    User user = currentUser.requireUser();
    if (bindingResult.hasErrors()) {
      model.addAttribute("user", user);

      return "auth/verify-phone";
    }

    try {
      phoneVerificationService.verifyOtp(user.getId(), verifyOtpRequest.getOtpCode());
      redirectAttributes.addFlashAttribute(
          "successMessage",
          "Chúc mừng! Số điện thoại " + user.getPhone() + " đã được xác thực thành công.");
      return "redirect:/account/verify-phone";
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
      return "redirect:/account/verify-phone";
    }
  }
}
