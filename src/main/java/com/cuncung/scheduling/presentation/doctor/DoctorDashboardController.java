package com.cuncung.scheduling.presentation.doctor;

import com.cuncung.clinical.infrastructure.persistence.MedicalRecordRepository;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorScheduleRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
    DoctorProfile doctor =
        doctorProfileRepository
            .findByUser_Id(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

    LocalDate today = LocalDate.now(clock);
    LocalDateTime dayStart = today.atStartOfDay();
    LocalDateTime dayEnd = today.plusDays(1).atStartOfDay();

    List<Appointment> allAppointments =
        appointmentRepository.findByDoctor_IdOrderByStartAtDesc(doctor.getId());
    List<Appointment> todayAppointments =
        appointmentRepository.findByDoctor_IdAndStartAtBetweenOrderByStartAtAsc(
            doctor.getId(), dayStart, dayEnd);

    long pendingCount =
        allAppointments.stream().filter(a -> a.getStatus() == AppointmentStatus.PENDING).count();
    long confirmedCount =
        allAppointments.stream().filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED).count();
    long completedCount =
        allAppointments.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();

    model.addAttribute("user", user);
    model.addAttribute("doctor", doctor);
    model.addAttribute("today", today);
    model.addAttribute(
        "schedules",
        doctorScheduleRepository.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctor.getId()));
    model.addAttribute("todayAppointments", todayAppointments);
    model.addAttribute("appointments", allAppointments);
    model.addAttribute("pendingCount", pendingCount);
    model.addAttribute("confirmedCount", confirmedCount);
    model.addAttribute("completedCount", completedCount);
    model.addAttribute(
        "medicalRecords",
        medicalRecordRepository.findByAppointment_Doctor_IdOrderByCreatedAtDesc(doctor.getId()));
    return "doctor/dashboard";
  }
}
