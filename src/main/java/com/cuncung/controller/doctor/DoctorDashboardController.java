package com.cuncung.controller.doctor;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.DoctorScheduleRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.security.CurrentUser;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller trang Tổng quan của Bác sĩ thú y (/doctor/dashboard).
 */
@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorDashboardController {

    private final CurrentUser currentUser;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final Clock clock;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = currentUser.requireUser();
        DoctorProfile doctor = doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

        LocalDate today = LocalDate.now(clock);
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = today.plusDays(1).atStartOfDay();

        List<Appointment> allAppointments = appointmentRepository.findByDoctor_IdOrderByStartAtDesc(doctor.getId());
        List<Appointment> todayAppointments = appointmentRepository
                .findByDoctor_IdAndStartAtBetweenOrderByStartAtAsc(doctor.getId(), dayStart, dayEnd);

        long pendingCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING)
                .count();
        long confirmedCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                .count();
        long completedCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        model.addAttribute("user", user);
        model.addAttribute("doctor", doctor);
        model.addAttribute("today", today);
        model.addAttribute("schedules", doctorScheduleRepository.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctor.getId()));
        model.addAttribute("todayAppointments", todayAppointments);
        model.addAttribute("appointments", allAppointments);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("medicalRecords", medicalRecordRepository.findByAppointment_Doctor_IdOrderByCreatedAtDesc(doctor.getId()));
        return "doctor/dashboard";
    }
}
