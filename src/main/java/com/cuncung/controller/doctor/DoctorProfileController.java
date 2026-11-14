package com.cuncung.controller.doctor;

import com.cuncung.dto.request.DoctorProfileUpdateRequest;
import com.cuncung.dto.request.PasswordChangeRequest;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.User;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AuthService;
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

/**
 * Controller quản lý Hồ sơ chuyên môn và Đổi mật khẩu của Bác sĩ thú y (/doctor/profile).
 */
@Controller
@RequestMapping("/doctor/profile")
@RequiredArgsConstructor
public class DoctorProfileController {

    private final CurrentUser currentUser;
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AuthService authService;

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
            bindingResult.rejectValue("phone", "phone.duplicate", "Số điện thoại này đã được tài khoản khác sử dụng.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("doctor", doctor);
            model.addAttribute("passwordForm", new PasswordChangeRequest());
            return "doctor/profile";
        }

        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone().trim());
        userRepository.save(user);

        doctor.setSpecialization(form.getSpecialization().trim());
        doctor.setYearsOfExperience(form.getYearsOfExperience());
        doctor.setBio(form.getBio() != null && !form.getBio().isBlank() ? form.getBio().trim() : null);
        doctor.setAcceptingAppointments(form.isAcceptingAppointments());
        doctorProfileRepository.save(doctor);

        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật hồ sơ chuyên môn Bác sĩ thành công.");
        return "redirect:/doctor/profile";
    }

    @PostMapping("/password")
    public String changePassword(
            @Valid @ModelAttribute("passwordForm") PasswordChangeRequest form,
            BindingResult bindingResult,
            Model model,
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
            redirectAttributes.addFlashAttribute("successMessage", "Đã đổi mật khẩu tài khoản Bác sĩ thành công.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/profile";
    }

    private DoctorProfile requireDoctorProfile(User user) {
        return doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
    }
}

