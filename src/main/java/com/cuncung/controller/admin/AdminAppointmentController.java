package com.cuncung.controller.admin;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.ServiceResource;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.ServiceResourceRepository;
import com.cuncung.service.AppointmentQueryService;
import com.cuncung.service.AppointmentQueryService.AdminAppointmentCounts;
import com.cuncung.service.AppointmentService;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller thống nhất cho menu "Quản lý lịch hẹn" (/admin/appointments):
 * - Tab 1 (appointments): Báo cáo số lượng, tìm kiếm/lọc, danh sách lịch hẹn (có cột Phân loại Khám bệnh / Dịch vụ), phân trang DB-level.
 * - Tab 2 (services): Cấu hình Khu vực Spa & Danh mục Dịch vụ Khám / Spa.
 */
@Controller
@RequestMapping("/admin/appointments")
@RequiredArgsConstructor
public class AdminAppointmentController {

    private final AppointmentRepository appointmentRepository;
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
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFilter,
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

        Page<Appointment> appointmentPage = appointmentQueryService.searchAdminAppointments(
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

    @PostMapping("/services")
    @Transactional
    public String createService(
            @RequestParam("code") String code,
            @RequestParam("name") String name,
            @RequestParam("serviceType") ServiceType serviceType,
            @RequestParam("price") BigDecimal price,
            @RequestParam("durationMinutes") Integer durationMinutes,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "imageUrl", required = false) String imageUrl,
            RedirectAttributes redirectAttributes) {

        String normalizedCode = code.trim().toUpperCase();
        if (serviceItemRepository.existsByCodeIgnoreCase(normalizedCode)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã dịch vụ '" + normalizedCode + "' đã tồn tại.");
            return "redirect:/admin/appointments?tab=services";
        }

        if (durationMinutes <= 0 || durationMinutes % 30 != 0) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Thời lượng dịch vụ phải là bội số của 30 phút (30, 60, 90, 120 phút).");
            return "redirect:/admin/appointments?tab=services";
        }

        ServiceItem service = new ServiceItem();
        service.setCode(normalizedCode);
        service.setName(name.trim());
        service.setServiceType(serviceType);
        service.setPrice(price);
        service.setDurationMinutes(durationMinutes);
        service.setDescription(description != null && !description.isBlank() ? description.trim() : null);
        service.setImageUrl(imageUrl != null && !imageUrl.isBlank() ? imageUrl.trim() : null);
        service.setActive(true);

        if (serviceType == ServiceType.GROOMING) {
            List<ServiceResource> resources = serviceResourceRepository.findAll();
            if (!resources.isEmpty()) {
                service.setResource(resources.getFirst());
            }
        }

        serviceItemRepository.save(service);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm dịch vụ '" + service.getName() + "' thành công.");
        return "redirect:/admin/appointments?tab=services";
    }

    @PostMapping("/services/{id}/toggle-active")
    @Transactional
    public String toggleServiceActive(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        ServiceItem service = serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ."));
        service.setActive(!service.isActive());
        serviceItemRepository.save(service);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật trạng thái dịch vụ '" + service.getName() + "'.");
        return "redirect:/admin/appointments?tab=services";
    }

    @PostMapping("/resources/{id}")
    @Transactional
    public String updateResourceCapacity(
            @PathVariable Long id,
            @RequestParam("capacity") Integer capacity,
            @RequestParam("openTime") LocalTime openTime,
            @RequestParam("closeTime") LocalTime closeTime,
            RedirectAttributes redirectAttributes) {

        ServiceResource resource = serviceResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu vực dịch vụ."));
        resource.setCapacity(Math.max(1, capacity));
        resource.setOpenTime(openTime);
        resource.setCloseTime(closeTime);
        serviceResourceRepository.save(resource);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật công suất phục vụ đồng thời (" + resource.getCapacity() + " chỗ) cho " + resource.getName() + ".");
        return "redirect:/admin/appointments?tab=services";
    }
}
