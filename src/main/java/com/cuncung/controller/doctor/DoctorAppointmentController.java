package com.cuncung.controller.doctor;

import com.cuncung.dto.request.MedicalRecordRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AppointmentService;
import com.cuncung.service.MedicalRecordService;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Lịch khám được phân công cho Bác sĩ (/doctor/appointments)
 * và lập/cập nhật Hồ sơ bệnh án (/doctor/appointments/{id}/medical-record).
 */
@Controller
@RequestMapping("/doctor/appointments")
@RequiredArgsConstructor
public class DoctorAppointmentController {

    private final CurrentUser currentUser;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentService appointmentService;
    private final MedicalRecordService medicalRecordService;
    private final Clock clock;

    @GetMapping
    public String listAppointments(
            @RequestParam(name = "status", required = false) AppointmentStatus statusFilter,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFilter,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model) {

        DoctorProfile doctor = requireCurrentDoctor();
        LocalDate today = LocalDate.now(clock);
        List<Appointment> allDoctorAppointments = appointmentRepository.findByDoctor_IdOrderByStartAtDesc(doctor.getId());

        long todayCount = allDoctorAppointments.stream()
                .filter(a -> a.getStartAt().toLocalDate().equals(today))
                .count();
        long pendingCount = allDoctorAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING)
                .count();
        long confirmedCount = allDoctorAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                .count();

        String normalizedKeyword = keyword != null && !keyword.isBlank() ? keyword.trim().toLowerCase() : null;

        List<Appointment> appointments = allDoctorAppointments.stream()
                .filter(a -> statusFilter == null || a.getStatus() == statusFilter)
                .filter(a -> dateFilter == null || a.getStartAt().toLocalDate().equals(dateFilter))
                .filter(a -> normalizedKeyword == null
                        || (a.getCode() != null && a.getCode().toLowerCase().contains(normalizedKeyword))
                        || (a.getCustomer() != null && a.getCustomer().getFullName() != null
                                && a.getCustomer().getFullName().toLowerCase().contains(normalizedKeyword))
                        || (a.getPet() != null && a.getPet().getName() != null
                                && a.getPet().getName().toLowerCase().contains(normalizedKeyword)))
                .toList();

        model.addAttribute("doctor", doctor);
        model.addAttribute("today", today);
        model.addAttribute("totalCount", allDoctorAppointments.size());
        model.addAttribute("todayCount", todayCount);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("appointments", appointments);
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("selectedDate", dateFilter);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        return "doctor/appointments";
    }

    @GetMapping("/{id}")
    public String appointmentDetail(@PathVariable Long id, Model model) {
        DoctorProfile doctor = requireCurrentDoctor();
        Appointment appointment = appointmentService.requireDoctorAppointment(id, doctor.getId());

        Optional<MedicalRecord> existingRecord = medicalRecordRepository.findByAppointment_Id(appointment.getId());
        MedicalRecordRequest form = new MedicalRecordRequest();
        if (existingRecord.isPresent()) {
            MedicalRecord r = existingRecord.get();
            form.setWeightKg(r.getWeightKg());
            form.setTemperatureC(r.getTemperatureC());
            form.setSymptoms(r.getSymptoms());
            form.setDiagnosis(r.getDiagnosis());
            form.setTreatment(r.getTreatment());
            form.setNotes(r.getNotes());
            form.setFollowUpDate(r.getFollowUpDate());
        } else if (appointment.getPet() != null && appointment.getPet().getWeightKg() != null) {
            form.setWeightKg(appointment.getPet().getWeightKg());
        }

        populateDetailModel(model, doctor, appointment, existingRecord.orElse(null), form);
        return "doctor/appointment-detail";
    }

    @PostMapping("/{id}/confirm")
    public String confirmAppointment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            Appointment apt = appointmentService.confirmByDoctor(id, doctor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã xác nhận lịch khám " + apt.getCode() + " thành công.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/appointments/" + id;
    }

    @PostMapping("/{id}/no-show")
    public String markNoShow(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            Appointment apt = appointmentService.markNoShowByDoctor(id, doctor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã đánh dấu khách vắng mặt (NO_SHOW) cho lịch khám " + apt.getCode() + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/appointments/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            @RequestParam(name = "cancelReason", required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            Appointment apt = appointmentService.cancelByDoctor(id, doctor.getId(), cancelReason);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã hủy lịch khám " + apt.getCode() + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/appointments/" + id;
    }

    @PostMapping("/{id}/medical-record")
    public String saveMedicalRecord(
            @PathVariable Long id,
            @Valid @ModelAttribute("recordForm") MedicalRecordRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        Appointment appointment = appointmentService.requireDoctorAppointment(id, doctor.getId());
        MedicalRecord existingRecord = medicalRecordRepository.findByAppointment_Id(appointment.getId()).orElse(null);

        if (bindingResult.hasErrors()) {
            populateDetailModel(model, doctor, appointment, existingRecord, form);
            return "doctor/appointment-detail";
        }

        try {
            MedicalRecord saved = medicalRecordService.saveOrUpdateByDoctor(id, doctor.getId(), form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã lưu hồ sơ bệnh án " + saved.getCode()
                            + " và cập nhật trạng thái lịch khám thành Hoàn thành (COMPLETED).");
            return "redirect:/doctor/appointments/" + id;
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateDetailModel(model, doctor, appointment, existingRecord, form);
            return "doctor/appointment-detail";
        }
    }

    private void populateDetailModel(
            Model model,
            DoctorProfile doctor,
            Appointment appointment,
            MedicalRecord existingRecord,
            MedicalRecordRequest form) {

        List<MedicalRecord> petHistory = medicalRecordService.getRecordsByPet(appointment.getPet().getId());
        model.addAttribute("doctor", doctor);
        model.addAttribute("appointment", appointment);
        model.addAttribute("existingRecord", existingRecord);
        model.addAttribute("recordForm", form);
        model.addAttribute("petHistory", petHistory);
    }

    private DoctorProfile requireCurrentDoctor() {
        User user = currentUser.requireUser();
        return doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
    }
}

