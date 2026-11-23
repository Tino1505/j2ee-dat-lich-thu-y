package com.cuncung.controller.customer;

import com.cuncung.dto.request.PasswordChangeRequest;
import com.cuncung.dto.request.ProfileUpdateRequest;
import com.cuncung.entity.CustomerProfile;
import com.cuncung.entity.User;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.CustomerProfileRepository;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.PetRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Hồ sơ cá nhân & Đổi mật khẩu của Khách hàng (/account/profile).
 * Đảm bảo quy tắc BR-ACC-08: khi đổi số điện thoại sang số mới, tự động đặt lại phoneVerified = false.
 */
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

    @GetMapping("/profile")
    public String profilePage(Model model) {
        User user = currentUser.requireUser();
        CustomerProfile profile = customerProfileRepository.findByUser_Id(user.getId())
                .orElseGet(CustomerProfile::new);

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
    @Transactional
    public String updateProfile(
            @Valid @ModelAttribute("profileForm") ProfileUpdateRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = currentUser.requireUser();
        CustomerProfile profile = customerProfileRepository.findByUser_Id(user.getId())
                .orElseGet(() -> {
                    CustomerProfile cp = new CustomerProfile();
                    cp.setUser(user);
                    return cp;
                });

        if (bindingResult.hasErrors()) {
            model.addAttribute("passwordForm", new PasswordChangeRequest());
            populateCommonAttributes(model, user, profile);
            return "customer/profile";
        }

        String newPhone = form.getPhone().trim();
        if (userRepository.existsByPhoneAndIdNot(newPhone, user.getId())) {
            bindingResult.rejectValue(
                    "phone",
                    "duplicate",
                    "Số điện thoại '" + newPhone + "' đã được sử dụng bởi tài khoản khác.");
            model.addAttribute("passwordForm", new PasswordChangeRequest());
            populateCommonAttributes(model, user, profile);
            return "customer/profile";
        }

        boolean phoneChanged = !Objects.equals(user.getPhone(), newPhone);
        user.setFullName(form.getFullName() != null && !form.getFullName().isBlank() ? form.getFullName().trim() : null);
        user.setPhone(newPhone);

        if (phoneChanged) {
            user.setPhoneVerified(false);
            user.setPhoneVerifiedAt(null);
        }
        userRepository.save(user);

        profile.setGender(form.getGender());
        profile.setDateOfBirth(form.getDateOfBirth());
        profile.setAddress(form.getAddress() != null && !form.getAddress().isBlank() ? form.getAddress().trim() : null);
        customerProfileRepository.save(profile);

        if (phoneChanged) {
            redirectAttributes.addFlashAttribute(
                    "warningMessage",
                    "Bạn vừa thay đổi số điện thoại. Vui lòng xác thực lại số điện thoại mới bằng mã OTP!");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin hồ sơ cá nhân thành công!");
        }
        return "redirect:/account/profile";
    }

    @PostMapping("/change-password")
    @Transactional
    public String changePassword(
            @Valid @ModelAttribute("passwordForm") PasswordChangeRequest form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return "redirect:/account/profile";
        }

        User user = currentUser.requireUser();
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPasswordHash())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu hiện tại không chính xác.");
            return "redirect:/account/profile";
        }

        if (!Objects.equals(form.getNewPassword(), form.getConfirmPassword())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu xác nhận không khớp với mật khẩu mới.");
            return "redirect:/account/profile";
        }

        user.setPasswordHash(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        return "redirect:/account/profile";
    }

    private void populateCommonAttributes(Model model, User user, CustomerProfile profile) {
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        model.addAttribute("pets", petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(user.getId()));
        model.addAttribute("appointments", appointmentRepository.findByCustomer_IdOrderByStartAtDesc(user.getId()));
        model.addAttribute("orders", orderRepository.findByCustomer_IdOrderByCreatedAtDesc(user.getId()));
    }
}
