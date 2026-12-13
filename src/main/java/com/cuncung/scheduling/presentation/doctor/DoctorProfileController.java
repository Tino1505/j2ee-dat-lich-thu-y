package com.cuncung.scheduling.presentation.doctor;

import com.cuncung.identity.application.AuthService;
import com.cuncung.identity.application.dto.request.PasswordChangeRequest;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.application.dto.request.DoctorProfileUpdateRequest;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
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
@RequestMapping("/doctor/profile")
@RequiredArgsConstructor
public class DoctorProfileController {

  private final CurrentUser currentUser;
  private final UserRepository userRepository;
  private final DoctorProfileRepository doctorProfileRepository;
  private final AuthService authService;
  private final com.cuncung.customer.application.ProfileService profileService;

  @GetMapping
  public String showProfile(Model model) {
    User user = currentUser.requireUser();
    DoctorProfile doctor = requireDoctorProfile(user);

    DoctorProfileUpdateRequest profileForm = new DoctorProfileUpdateRequest();
    profileForm.setFullName(user.getFullName());
    profileForm.setPhone(user.getPhone());
    profileForm.setSpecialization(doctor.getSpecialization());
    profileForm.setYearsOfExperience(doctor.getYearsOfExperience());
    profileForm.setBio(doctor.getBio());
    profileForm.setAcceptingAppointments(doctor.isAcceptingAppointments());

    model.addAttribute("user", user);
    model.addAttribute("doctor", doctor);
    model.addAttribute("profileForm", profileForm);
    model.addAttribute("passwordForm", new PasswordChangeRequest());
    return "doctor/profile";
  }

  @PostMapping
  public String updateProfile(
      @Valid @ModelAttribute("profileForm") DoctorProfileUpdateRequest form,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {

    User user = currentUser.requireUser();
    DoctorProfile doctor = requireDoctorProfile(user);

    if (userRepository.existsByPhoneAndIdNot(form.getPhone().trim(), user.getId())) {
      bindingResult.rejectValue(
          "phone", "phone.duplicate", "Số điện thoại này đã được tài khoản khác sử dụng.");
    }

    if (bindingResult.hasErrors()) {
      model.addAttribute("user", user);
      model.addAttribute("doctor", doctor);
      model.addAttribute("passwordForm", new PasswordChangeRequest());
      return "doctor/profile";
    }

    try {
      profileService.updateDoctor(user.getId(), form);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật hồ sơ chuyên môn.");
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/doctor/profile";
  }

  @PostMapping("/password")
  public String changePassword(
      @Valid @ModelAttribute("passwordForm") PasswordChangeRequest form,
      BindingResult bindingResult,
      Model model,
      jakarta.servlet.http.HttpSession session,
      RedirectAttributes redirectAttributes) {

    User user = currentUser.requireUser();
    DoctorProfile doctor = requireDoctorProfile(user);

    if (bindingResult.hasErrors()) {
      DoctorProfileUpdateRequest profileForm = new DoctorProfileUpdateRequest();
      profileForm.setFullName(user.getFullName());
      profileForm.setPhone(user.getPhone());
      profileForm.setSpecialization(doctor.getSpecialization());
      profileForm.setYearsOfExperience(doctor.getYearsOfExperience());
      profileForm.setBio(doctor.getBio());
      profileForm.setAcceptingAppointments(doctor.isAcceptingAppointments());

      model.addAttribute("user", user);
      model.addAttribute("doctor", doctor);
      model.addAttribute("profileForm", profileForm);
      return "doctor/profile";
    }

    try {
      authService.changePassword(user.getId(), form.getCurrentPassword(), form.getNewPassword());
      session.invalidate();
      org.springframework.security.core.context.SecurityContextHolder.clearContext();

      redirectAttributes.addFlashAttribute(
          "successMessage", "Đã đổi mật khẩu tài khoản Bác sĩ thành công.");
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication()
            == null
        ? "redirect:/login?passwordChanged"
        : "redirect:/doctor/profile";
  }

  private DoctorProfile requireDoctorProfile(User user) {
    return doctorProfileRepository
        .findByUser_Id(user.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
  }
}
