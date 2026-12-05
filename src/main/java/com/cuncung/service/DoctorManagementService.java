package com.cuncung.service;

import com.cuncung.dto.request.DoctorCreateRequest;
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
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ quản trị Đội ngũ Bác sĩ thú y (tạo tài khoản, cập nhật hồ sơ, bật/tắt tiếp nhận lịch).
 */
@Service
@RequiredArgsConstructor
public class DoctorManagementService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<DoctorProfile> listAllDoctors() {
        return doctorProfileRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<DoctorSchedule> listAllSchedules() {
        return doctorScheduleRepository.findAllByOrderByDoctor_IdAscDayOfWeekAscStartTimeAsc();
    }

    /**
     * Tạo tài khoản ROLE_DOCTOR, hồ sơ bác sĩ và khởi tạo ca trực mặc định Thứ 2 – Thứ 7.
     */
    @Transactional
    public DoctorProfile createDoctor(DoctorCreateRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedPhone = request.getPhone().trim();
        String normalizedLicense = request.getLicenseNumber().trim().toUpperCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException("Email '" + normalizedEmail + "' đã tồn tại trong hệ thống.");
        }
        if (userRepository.existsByPhone(normalizedPhone)) {
            throw new BusinessException("Số điện thoại '" + normalizedPhone + "' đã tồn tại trong hệ thống.");
        }
        if (doctorProfileRepository.existsByLicenseNumberIgnoreCase(normalizedLicense)) {
            throw new BusinessException("Số chứng chỉ hành nghề '" + normalizedLicense + "' đã được đăng ký.");
        }

        Role doctorRole = roleRepository.findByName(RoleName.ROLE_DOCTOR)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò ROLE_DOCTOR."));

        User user = new User();
        user.setRole(doctorRole);
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(normalizedPhone);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneVerified(true);
        user.setPhoneVerifiedAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        DoctorProfile profile = new DoctorProfile();
        profile.setUser(savedUser);
        profile.setSpecialization(request.getSpecialization().trim());
        profile.setLicenseNumber(normalizedLicense);
        profile.setYearsOfExperience(request.getYearsOfExperience() != null ? request.getYearsOfExperience() : 0);
        profile.setBio(request.getBio() != null && !request.getBio().isBlank() ? request.getBio().trim() : null);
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

        return savedDoctor;
    }

    /**
     * Bật/tắt trạng thái tiếp nhận lịch mới của bác sĩ.
     * Trả về kết quả gồm bác sĩ đã cập nhật và số lịch sắp tới (nếu đang chuyển sang tạm ngưng).
     */
    @Transactional
    public ToggleAcceptingResult toggleDoctorAccepting(Long doctorId) {
        DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
        boolean nextAccepting = !doctor.isAcceptingAppointments();
        doctor.setAcceptingAppointments(nextAccepting);
        doctorProfileRepository.save(doctor);

        int upcomingCount = 0;
        if (!nextAccepting) {
            LocalDateTime now = LocalDateTime.now(clock);
            upcomingCount = appointmentRepository.findActiveByDoctorAndRange(
                    doctor.getId(), now, now.plusYears(1), AvailabilityService.ACTIVE_APPOINTMENT_STATUSES).size();
        }
        return new ToggleAcceptingResult(doctor, nextAccepting, upcomingCount);
    }

    @Transactional
    public DoctorProfile updateDoctor(
            Long doctorId,
            String fullName,
            String phone,
            String specialization,
            Integer yearsOfExperience,
            String bio) {

        DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
        User user = doctor.getUser();
        String normalizedPhone = phone != null ? phone.trim() : "";
        if (normalizedPhone.isEmpty()) {
            throw new BusinessException("Số điện thoại bác sĩ không được để trống.");
        }
        if (userRepository.existsByPhoneAndIdNot(normalizedPhone, user.getId())) {
            throw new BusinessException(
                    "Số điện thoại '" + normalizedPhone + "' đã được sử dụng bởi tài khoản khác.");
        }
        user.setFullName(fullName != null ? fullName.trim() : user.getFullName());
        user.setPhone(normalizedPhone);
        userRepository.save(user);

        doctor.setSpecialization(specialization != null ? specialization.trim() : doctor.getSpecialization());
        doctor.setYearsOfExperience(yearsOfExperience != null ? Math.max(0, yearsOfExperience) : 0);
        doctor.setBio(bio != null && !bio.isBlank() ? bio.trim() : null);
        return doctorProfileRepository.save(doctor);
    }

    public record ToggleAcceptingResult(DoctorProfile doctor, boolean accepting, int upcomingCount) {}
}
