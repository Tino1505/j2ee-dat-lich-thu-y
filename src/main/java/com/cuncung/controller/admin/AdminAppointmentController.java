package com.cuncung.controller.admin;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.service.AppointmentService;
import java.time.LocalDate;
import java.util.List;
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
    private final AppointmentService appointmentService;

    @GetMapping
    public String listAppointments(
            @RequestParam(name = "status", required = false) AppointmentStatus statusFilter,
            @RequestParam(name = "serviceType", required = false) ServiceType typeFilter,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFilter,
            Model model) {

        List<Appointment> appointments = appointmentRepository.findAllByOrderByStartAtDesc()
                .stream()
                .filter(a -> statusFilter == null || a.getStatus() == statusFilter)
                .filter(a -> typeFilter == null || a.getService().getServiceType() == typeFilter)
                .filter(a -> dateFilter == null || a.getStartAt().toLocalDate().equals(dateFilter))
                .toList();

        model.addAttribute("appointments", appointments);
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("serviceTypes", ServiceType.values());
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("selectedType", typeFilter);
        model.addAttribute("selectedDate", dateFilter);
        return "admin/appointments";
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

