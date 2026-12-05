package com.cuncung.controller.admin;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.service.AppointmentQueryService;
import com.cuncung.service.AppointmentQueryService.AdminAppointmentCounts;
import com.cuncung.service.AppointmentService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
    private final AppointmentQueryService appointmentQueryService;

    @GetMapping
    public String listAppointments(
            @RequestParam(name = "status", required = false) AppointmentStatus statusFilter,
            @RequestParam(name = "serviceType", required = false) ServiceType typeFilter,
            @RequestParam(name = "doctorId", required = false) Long doctorId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFilter,
            @RequestParam(defaultValue = "startAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        AdminAppointmentCounts counts = appointmentQueryService.getAdminCounts();
        Page<Appointment> appointmentPage = appointmentQueryService.searchAdminAppointments(
                statusFilter, typeFilter, doctorId, dateFilter, keyword, sortBy, sortDir, page, size);
        List<Appointment> appointments = appointmentPage.getContent();

        Map<Long, List<AppointmentStatus>> allowedStatusesById = new LinkedHashMap<>();
        for (Appointment apt : appointments) {
            allowedStatusesById.put(apt.getId(), appointmentService.getAllowedNextStatusesForAdmin(apt));
        }

        model.addAttribute("totalCount", counts.total());
        model.addAttribute("vetCount", counts.vet());
        model.addAttribute("groomingCount", counts.grooming());
        model.addAttribute("pendingCount", counts.pending());
        model.addAttribute("appointmentPage", appointmentPage);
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
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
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

