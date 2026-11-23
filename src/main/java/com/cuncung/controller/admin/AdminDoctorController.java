package com.cuncung.controller.admin;

import com.cuncung.dto.request.DoctorScheduleRequest;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.DoctorSchedule;
import com.cuncung.entity.Role;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.RoleName;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.DoctorScheduleRepository;
import com.cuncung.repository.RoleRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.service.AvailabilityService;
import com.cuncung.service.DoctorScheduleService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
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
 * Controller quản lý Đội ngũ Bác sĩ thú y & Ca trực (/admin/doctors).
 */
@Controller
@RequestMapping("/admin/doctors")
@RequiredArgsConstructor
public class AdminDoctorController {

    private static final Map<Integer, String> DAY_NAMES = new LinkedHashMap<>();

    static {
        DAY_NAMES.put(1, "Thứ Hai");
        DAY_NAMES.put(2, "Thứ Ba");
        DAY_NAMES.put(3, "Thứ Tư");
        DAY_NAMES.put(4, "Thứ Năm");
        DAY_NAMES.put(5, "Thứ Sáu");
        DAY_NAMES.put(6, "Thứ Bảy");
        DAY_NAMES.put(7, "Chủ Nhật");
    }

    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorScheduleService doctorScheduleService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @GetMapping
    public String listDoctors(Model model) {
        List<DoctorProfile> doctors = doctorProfileRepository.findAllByOrderByIdAsc();
        model.addAttribute("doctors", doctors);
        model.addAttribute("dayNames", DAY_NAMES);
        model.addAttribute("schedules", doctorScheduleRepository.findAllByOrderByDoctor_IdAscDayOfWeekAscStartTimeAsc());
        return "admin/doctors";
    }

    @PostMapping
    @Transactional
    public String createDoctor(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            @RequestParam("specialization") String specialization,
            @RequestParam("licenseNumber") String licenseNumber,
            @RequestParam(name = "yearsOfExperience", defaultValue = "3") Integer yearsOfExperience,
            @RequestParam(name = "bio", required = false) String bio,
            RedirectAttributes redirectAttributes) {

        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPhone = phone.trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Email '" + normalizedEmail + "' đã tồn tại.");
            return "redirect:/admin/doctors";
        }
        if (userRepository.existsByPhone(normalizedPhone)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Số điện thoại '" + normalizedPhone + "' đã tồn tại.");
            return "redirect:/admin/doctors";
        }

        Role doctorRole = roleRepository.findByName(RoleName.ROLE_DOCTOR)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò ROLE_DOCTOR."));

        User user = new User();
        user.setRole(doctorRole);
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPhone(normalizedPhone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setPhoneVerified(true);
        user.setPhoneVerifiedAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        DoctorProfile profile = new DoctorProfile();
        profile.setUser(savedUser);
        profile.setSpecialization(specialization.trim());
        profile.setLicenseNumber(licenseNumber.trim().toUpperCase());
        profile.setYearsOfExperience(yearsOfExperience);
        profile.setBio(bio != null && !bio.isBlank() ? bio.trim() : null);
        profile.setAcceptingAppointments(true);
        DoctorProfile savedDoctor = doctorProfileRepository.save(profile);

        // Khởi tạo ca trực mặc định Thứ Hai -> Thứ Bảy (08:00-12:00 và 13:30-17:30)
        for (int dow = 1; dow <= 6; dow++) {
            DoctorSchedule morning = new DoctorSchedule();
            morning.setDoctor(savedDoctor);
            morning.setDayOfWeek(dow);
            morning.setStartTime(LocalTime.of(8, 0));
            morning.setEndTime(LocalTime.of(12, 0));
            morning.setActive(true);
            doctorScheduleRepository.save(morning);

            DoctorSchedule afternoon = new DoctorSchedule();
            afternoon.setDoctor(savedDoctor);
            afternoon.setDayOfWeek(dow);
            afternoon.setStartTime(LocalTime.of(13, 30));
            afternoon.setEndTime(LocalTime.of(17, 30));
            afternoon.setActive(true);
            doctorScheduleRepository.save(afternoon);
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã tạo tài khoản Bác sĩ '" + savedUser.getFullName() + "' kèm lịch trực mặc định Thứ 2 – Thứ 7.");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/{id}/toggle-accepting")
    @Transactional
    public String toggleDoctorAccepting(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = doctorProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
        boolean nextAccepting = !doctor.isAcceptingAppointments();
        doctor.setAcceptingAppointments(nextAccepting);
        doctorProfileRepository.save(doctor);

        if (!nextAccepting) {
            LocalDateTime now = LocalDateTime.now(clock);
            int upcomingCount = appointmentRepository.findActiveByDoctorAndRange(
                    doctor.getId(), now, now.plusYears(1), AvailabilityService.ACTIVE_APPOINTMENT_STATUSES).size();
            if (upcomingCount > 0) {
                redirectAttributes.addFlashAttribute(
                        "warningMessage",
                        "Đã tạm ngưng nhận lịch mới cho " + doctor.getUser().getFullName()
                                + ". Lưu ý: bác sĩ vẫn còn " + upcomingCount + " lịch khám sắp tới cần xử lý.");
                return "redirect:/admin/doctors";
            }
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật trạng thái nhận lịch của " + doctor.getUser().getFullName() + ".");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/{id}/update")
    @Transactional
    public String updateDoctor(
            @PathVariable Long id,
            @RequestParam("fullName") String fullName,
            @RequestParam("phone") String phone,
            @RequestParam("specialization") String specialization,
            @RequestParam("yearsOfExperience") Integer yearsOfExperience,
            @RequestParam(name = "bio", required = false) String bio,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = doctorProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
        User user = doctor.getUser();
        String normalizedPhone = phone.trim();
        if (userRepository.existsByPhoneAndIdNot(normalizedPhone, user.getId())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Số điện thoại '" + normalizedPhone + "' đã được sử dụng bởi tài khoản khác.");
            return "redirect:/admin/doctors";
        }
        user.setFullName(fullName.trim());
        user.setPhone(normalizedPhone);
        userRepository.save(user);

        doctor.setSpecialization(specialization.trim());
        doctor.setYearsOfExperience(yearsOfExperience != null ? yearsOfExperience : 0);
        doctor.setBio(bio != null && !bio.isBlank() ? bio.trim() : null);
        doctorProfileRepository.save(doctor);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật thông tin hồ sơ Bác sĩ '" + user.getFullName() + "' thành công.");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/{id}/schedules")
    public String addDoctorShift(
            @PathVariable Long id,
            @RequestParam("dayOfWeek") Integer dayOfWeek,
            @RequestParam("startTime") LocalTime startTime,
            @RequestParam("endTime") LocalTime endTime,
            RedirectAttributes redirectAttributes) {

        DoctorScheduleRequest request = new DoctorScheduleRequest();
        request.setDayOfWeek(dayOfWeek);
        request.setStartTime(startTime);
        request.setEndTime(endTime);

        try {
            doctorScheduleService.addSchedule(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm ca trực mới cho bác sĩ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/doctors";
    }
}

