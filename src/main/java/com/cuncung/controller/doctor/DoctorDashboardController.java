package com.cuncung.controller.doctor;

import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.User;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.DoctorScheduleRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.security.CurrentUser;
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

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = currentUser.requireUser();
        DoctorProfile doctor = doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

        model.addAttribute("user", user);
        model.addAttribute("doctor", doctor);
        model.addAttribute("schedules", doctorScheduleRepository.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctor.getId()));
        model.addAttribute("appointments", appointmentRepository.findByDoctor_IdOrderByStartAtDesc(doctor.getId()));
        model.addAttribute("medicalRecords", medicalRecordRepository.findByAppointment_Doctor_IdOrderByCreatedAtDesc(doctor.getId()));
        return "doctor/dashboard";
    }
}

