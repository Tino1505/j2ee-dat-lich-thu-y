package com.cuncung.controller.admin;

import com.cuncung.entity.User;
import com.cuncung.entity.enums.RoleName;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.service.AvailabilityService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
 * Controller quản lý Tài khoản & Khách hàng (/admin/users).
 * Tuân thủ BR-ACC-10: Tài khoản ROLE_ADMIN duy nhất không thể bị khóa hoặc thay đổi vai trò.
 */
@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final Clock clock;

    @GetMapping
    public String listUsers(
            @RequestParam(name = "role", required = false) RoleName roleFilter,
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model) {

        Page<User> userPage = userRepository.searchUsers(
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
    @Transactional
    public String toggleUserEnabled(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng."));

        if (user.getRole().getName() == RoleName.ROLE_ADMIN) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Tài khoản Quản trị viên duy nhất (ROLE_ADMIN) được bảo vệ và không thể bị khóa (BR-ACC-10).");
            return "redirect:/admin/users";
        }

        // Bảo vệ lịch hẹn tương lai khi khóa tài khoản Bác sĩ (Phase 1 Audit)
        if (user.isEnabled() && user.getRole().getName() == RoleName.ROLE_DOCTOR) {
            var doctorOpt = doctorProfileRepository.findByUser_Id(user.getId());
            if (doctorOpt.isPresent()) {
                LocalDateTime now = LocalDateTime.now(clock);
                int upcomingCount = appointmentRepository.findActiveByDoctorAndRange(
                        doctorOpt.get().getId(), now, now.plusYears(1), AvailabilityService.ACTIVE_APPOINTMENT_STATUSES).size();
                if (upcomingCount > 0) {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage",
                            "Không thể khóa tài khoản Bác sĩ '" + user.getFullName() + "' vì vẫn còn "
                                    + upcomingCount + " lịch khám sắp tới (Chờ/Đã xác nhận). Vui lòng điều phối hoặc hủy các lịch này trước.");
                    return "redirect:/admin/users";
                }
            }
        }

        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                (user.isEnabled() ? "Đã mở khóa " : "Đã khóa ") + "tài khoản " + user.getEmail() + ".");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/verify-phone")
    @Transactional
    public String verifyCustomerPhoneAtCounter(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng."));

        user.setPhoneVerified(true);
        user.setPhoneVerifiedAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã xác thực số điện thoại trực tiếp tại quầy cho tài khoản " + user.getEmail() + ".");
        return "redirect:/admin/users";
    }
}

