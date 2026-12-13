package com.cuncung.scheduling.presentation.admin;

import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.application.AppointmentQueryService;
import com.cuncung.scheduling.application.AppointmentQueryService.AdminAppointmentCounts;
import com.cuncung.scheduling.application.AppointmentService;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceItemRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceResourceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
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

@Controller
@RequestMapping("/admin/appointments")
@RequiredArgsConstructor
public class AdminAppointmentController {

  private final AppointmentRepository appointmentRepository;
  private final com.cuncung.scheduling.application.ServiceCatalogManagementService
      catalogManagement;
  private final DoctorProfileRepository doctorProfileRepository;
  private final ServiceItemRepository serviceItemRepository;
  private final ServiceResourceRepository serviceResourceRepository;
  private final AppointmentService appointmentService;
  private final AppointmentQueryService appointmentQueryService;

  @GetMapping
  public String listAppointments(
      @RequestParam(name = "tab", defaultValue = "appointments") String tab,
      @RequestParam(name = "status", required = false) AppointmentStatus statusFilter,
      @RequestParam(name = "serviceType", required = false) ServiceType typeFilter,
      @RequestParam(name = "doctorId", required = false) Long doctorId,
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate dateFilter,
      @RequestParam(defaultValue = "startAt") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      Model model) {

    String activeTab = "services".equalsIgnoreCase(tab) ? "services" : "appointments";

    AdminAppointmentCounts counts = appointmentQueryService.getAdminCounts();
    model.addAttribute("activeTab", activeTab);
    model.addAttribute("totalCount", counts.total());
    model.addAttribute("vetCount", counts.vet());
    model.addAttribute("groomingCount", counts.grooming());
    model.addAttribute("pendingCount", counts.pending());
    model.addAttribute("serviceTypes", ServiceType.values());

    if ("services".equals(activeTab)) {
      model.addAttribute("services", serviceItemRepository.findAllByOrderByServiceTypeAscNameAsc());
      model.addAttribute("resources", serviceResourceRepository.findAll());
      model.addAttribute("appointments", List.of());
      return "admin/appointments";
    }

    Page<Appointment> appointmentPage =
        appointmentQueryService.searchAdminAppointments(
            statusFilter, typeFilter, doctorId, dateFilter, keyword, sortBy, sortDir, page, size);
    List<Appointment> appointments = appointmentPage.getContent();

    Map<Long, List<AppointmentStatus>> allowedStatusesById = new LinkedHashMap<>();
    for (Appointment apt : appointments) {
      allowedStatusesById.put(apt.getId(), appointmentService.getAllowedNextStatusesForAdmin(apt));
    }

    model.addAttribute("appointmentPage", appointmentPage);
    model.addAttribute("appointments", appointments);
    model.addAttribute("allowedStatusesById", allowedStatusesById);
    model.addAttribute("doctors", doctorProfileRepository.findAllByOrderByIdAsc());
    model.addAttribute("statuses", AppointmentStatus.values());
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
    Appointment appointment =
        appointmentRepository
            .findWithDetailsById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + id));
    model.addAttribute("appointment", appointment);
    model.addAttribute("statuses", AppointmentStatus.values());
    model.addAttribute(
        "allowedNextStatuses", appointmentService.getAllowedNextStatusesForAdmin(appointment));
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
          "Đã cập nhật lịch hẹn "
              + updated.getCode()
              + " sang trạng thái '"
              + updated.getStatus().getDisplayName()
              + "'.");
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/appointments";
  }

  @PostMapping("/services")
  public String createService(
      @RequestParam("code") String code,
      @RequestParam("name") String name,
      @RequestParam("serviceType") ServiceType serviceType,
      @RequestParam("price") BigDecimal price,
      @RequestParam("durationMinutes") Integer durationMinutes,
      @RequestParam(name = "description", required = false) String description,
      @RequestParam(name = "imageUrl", required = false) String imageUrl,
      RedirectAttributes redirectAttributes) {

    try {
      catalogManagement.create(
          code, name, serviceType, price, durationMinutes, description, imageUrl);
      redirectAttributes.addFlashAttribute("successMessage", "Đã thêm dịch vụ.");
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/appointments?tab=services";
  }

  @PostMapping("/services/{id}/toggle-active")
  public String toggleServiceActive(@PathVariable Long id, RedirectAttributes redirectAttributes) {

    catalogManagement.toggle(id);
    redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật dịch vụ.");
    return "redirect:/admin/appointments?tab=services";
  }

  @PostMapping("/resources/{id}")
  public String updateResourceCapacity(
      @PathVariable Long id,
      @RequestParam("capacity") Integer capacity,
      @RequestParam("openTime") LocalTime openTime,
      @RequestParam("closeTime") LocalTime closeTime,
      RedirectAttributes redirectAttributes) {

    try {
      catalogManagement.resource(id, capacity, openTime, closeTime);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khu chăm sóc.");
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/appointments?tab=services";
  }
}
