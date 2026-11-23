package com.cuncung.controller.admin;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.service.AppointmentService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Toàn bộ Lịch hẹn Khám & Spa (/admin/appointments).
 */
@Controller
@RequestMapping("/admin/appointments")
@RequiredArgsConstructor
public class AdminAppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentService appointmentService;

    @GetMapping
    public String listAppointments(
            @RequestParam(name = "status", required = false) AppointmentStatus statusFilter,
            @RequestParam(name = "serviceType", required = false) ServiceType typeFilter,
            @RequestParam(name = "doctorId", required = false) Long doctorId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFilter,
            Model model) {

        List<Appointment> allAppointments = appointmentRepository.findAllByOrderByStartAtDesc();
        long vetCount = allAppointments.stream()
                .filter(a -> a.getService().getServiceType() == ServiceType.VET_EXAM)
                .count();
        long groomingCount = allAppointments.stream()
                .filter(a -> a.getService().getServiceType() == ServiceType.GROOMING)
                .count();
        long pendingCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING)
                .count();

        String normalizedKeyword = keyword != null && !keyword.isBlank() ? keyword.trim().toLowerCase() : null;

        List<Appointment> appointments = allAppointments.stream()
                .filter(a -> statusFilter == null || a.getStatus() == statusFilter)
                .filter(a -> typeFilter == null || a.getService().getServiceType() == typeFilter)
                .filter(a -> doctorId == null || (a.getDoctor() != null && a.getDoctor().getId().equals(doctorId)))
                .filter(a -> dateFilter == null || a.getStartAt().toLocalDate().equals(dateFilter))
                .filter(a -> normalizedKeyword == null
                        || (a.getCode() != null && a.getCode().toLowerCase().contains(normalizedKeyword))
                        || (a.getCustomer() != null && a.getCustomer().getFullName() != null
                                && a.getCustomer().getFullName().toLowerCase().contains(normalizedKeyword))
                        || (a.getPet() != null && a.getPet().getName() != null
                                && a.getPet().getName().toLowerCase().contains(normalizedKeyword)))
                .toList();

        Map<Long, List<AppointmentStatus>> allowedStatusesById = new LinkedHashMap<>();
        for (Appointment apt : appointments) {
            allowedStatusesById.put(apt.getId(), appointmentService.getAllowedNextStatusesForAdmin(apt));
        }

        model.addAttribute("totalCount", allAppointments.size());
        model.addAttribute("vetCount", vetCount);
        model.addAttribute("groomingCount", groomingCount);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("appointments", appointments);
        model.addAttribute("allowedStatusesById", allowedStatusesById);
        model.addAttribute("doctors", doctorProfileRepository.findAllByOrderByIdAsc());
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("serviceTypes", ServiceType.values());
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("selectedType", typeFilter);
        model.addAttribute("selectedDoctorId", doctorId);
        model.addAttribute("selectedDate", dateFilter);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        return "admin/appointments";
    }

    @GetMapping("/{id}")
    public String appointmentDetail(@PathVariable Long id, Model model) {
        Appointment appointment = appointmentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + id));
        model.addAttribute("appointment", appointment);
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("allowedNextStatuses", appointmentService.getAllowedNextStatusesForAdmin(appointment));
        return "admin/appointment-detail";
    }

    @PostMapping("/{id}/status")
    public String updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam("status") AppointmentStatus status,
            @RequestParam(name = "cancelReason", required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {

        try {
            Appointment updated = appointmentService.updateStatusByAdmin(id, status, cancelReason);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã cập nhật lịch hẹn " + updated.getCode() + " sang trạng thái '" + updated.getStatus().getDisplayName() + "'.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/appointments";
    }
}

