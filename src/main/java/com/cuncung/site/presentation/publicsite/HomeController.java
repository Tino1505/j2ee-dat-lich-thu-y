package com.cuncung.site.presentation.publicsite;

import com.cuncung.commerce.domain.ProductType;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.commerce.infrastructure.persistence.PromotionRepository;
import com.cuncung.platform.application.DatabaseInfoService;
import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceItemRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

  private final DatabaseInfoService databaseInfoService;
  private final ProductRepository productRepository;
  private final ServiceItemRepository serviceItemRepository;
  private final DoctorProfileRepository doctorProfileRepository;
  private final PromotionRepository promotionRepository;
  private final Clock clock;

  @GetMapping("/")
  public String home(Model model) {
    List<ServiceItem> allServices =
        serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc();
    List<ServiceItem> vetServices =
        allServices.stream().filter(s -> s.getServiceType() == ServiceType.VET_EXAM).toList();
    List<ServiceItem> groomingServices =
        allServices.stream().filter(s -> s.getServiceType() == ServiceType.GROOMING).toList();

    model.addAttribute("services", allServices);
    model.addAttribute("vetServices", vetServices);
    model.addAttribute("groomingServices", groomingServices);
    model.addAttribute(
        "doctors",
        doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc());
    model.addAttribute(
        "petListings",
        productRepository.findTop8ByProductTypeAndVisibleTrueOrderByCreatedAtDesc(ProductType.PET));
    model.addAttribute(
        "goodsProducts",
        productRepository.findTop8ByProductTypeAndVisibleTrueOrderByCreatedAtDesc(
            ProductType.GOODS));
    model.addAttribute(
        "promotions", promotionRepository.findActivePromotions(LocalDateTime.now(clock)));
    return "public/home";
  }
}
