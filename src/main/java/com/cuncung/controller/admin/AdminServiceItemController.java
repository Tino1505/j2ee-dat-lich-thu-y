package com.cuncung.controller.admin;

import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.ServiceResource;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.ServiceResourceRepository;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
 * Controller quản lý Dịch vụ Khám & Spa và Công suất Khu vực Grooming (/admin/services).
 */
@Controller
@RequestMapping("/admin/services")
@RequiredArgsConstructor
public class AdminServiceItemController {

    private final ServiceItemRepository serviceItemRepository;
    private final ServiceResourceRepository serviceResourceRepository;

    @GetMapping
    public String listServices(Model model) {
        model.addAttribute("services", serviceItemRepository.findAllByOrderByServiceTypeAscNameAsc());
        model.addAttribute("resources", serviceResourceRepository.findAll());
        model.addAttribute("serviceTypes", ServiceType.values());
        return "admin/services";
    }

    @PostMapping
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
            return "redirect:/admin/services";
        }

        if (durationMinutes <= 0 || durationMinutes % 30 != 0) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Thời lượng dịch vụ phải là bội số của 30 phút (30, 60, 90, 120 phút).");
            return "redirect:/admin/services";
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
                service.setResource(resources.get(0));
            }
        }

        serviceItemRepository.save(service);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm dịch vụ '" + service.getName() + "' thành công.");
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/toggle-active")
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
        return "redirect:/admin/services";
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
        return "redirect:/admin/services";
    }
}

