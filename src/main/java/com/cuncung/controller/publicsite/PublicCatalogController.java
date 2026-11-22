package com.cuncung.controller.publicsite;

import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.ServiceResourceRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller phục vụ trang giới thiệu Dịch vụ Khám & Spa (/services) – Ticket UI-02
 * và trang Khuyến mãi (/promotions).
 */
@Controller
@RequiredArgsConstructor
public class PublicCatalogController {

    private final ServiceItemRepository serviceItemRepository;
    private final ServiceResourceRepository serviceResourceRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PromotionRepository promotionRepository;
    private final Clock clock;

    @GetMapping("/services")
    public String servicesPage(Model model) {
        List<ServiceItem> allServices = serviceItemRepository.findAllByOrderByServiceTypeAscNameAsc();
        List<ServiceItem> vetServices = allServices.stream()
                .filter(s -> s.getServiceType() == ServiceType.VET_EXAM)
                .toList();
        List<ServiceItem> groomingServices = allServices.stream()
                .filter(s -> s.getServiceType() == ServiceType.GROOMING)
                .toList();

        model.addAttribute("services", allServices);
        model.addAttribute("vetServices", vetServices);
        model.addAttribute("groomingServices", groomingServices);
        model.addAttribute("doctors", doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc());
        serviceResourceRepository.findByCode("GROOMING_AREA")
                .ifPresent(res -> model.addAttribute("groomingResource", res));
        return "public/services";
    }

    @GetMapping("/promotions")
    public String promotionsPage(Model model) {
        model.addAttribute("promotions", promotionRepository.findActivePromotions(LocalDateTime.now(clock)));
        return "public/promotions";
    }
}

