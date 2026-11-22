package com.cuncung.controller.publicsite;

import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.service.DatabaseInfoService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller phục vụ Trang chủ (/) – Ticket UI-01:
 * Trọng tâm đề tài: Đặt lịch khám thú y (Chủ nuôi, thú cưng, bác sĩ, lịch khám, hồ sơ khám).
 * Nghiệp vụ cốt lõi: Không trùng lịch bác sĩ; chỉ cho đặt lịch còn trống.
 */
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
        List<ServiceItem> allServices = serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc();
        List<ServiceItem> vetServices = allServices.stream()
                .filter(s -> s.getServiceType() == ServiceType.VET_EXAM)
                .toList();
        List<ServiceItem> groomingServices = allServices.stream()
                .filter(s -> s.getServiceType() == ServiceType.GROOMING)
                .toList();

        model.addAttribute("db", databaseInfoService.getDatabaseInfo());
        model.addAttribute(
                "heroTitle",
                "Đặt lịch Khám Thú y Trực tuyến – Không trùng lịch Bác sĩ, chỉ đặt khung giờ còn trống");
        model.addAttribute(
                "heroDescription",
                "Hệ thống quản lý đồng bộ 5 thực thể cốt lõi: Chủ nuôi · Thú cưng · Bác sĩ · Lịch khám (ca 30 phút) · Hồ sơ khám (#MR). "
                        + "Tự động kiểm tra ca trực bác sĩ theo thời gian thực, khóa khung giờ đã đặt và lưu trữ bệnh án điện tử trọn đời cho bé cưng.");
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
                productRepository.findTop8ByProductTypeAndVisibleTrueOrderByCreatedAtDesc(ProductType.GOODS));
        model.addAttribute(
                "promotions",
                promotionRepository.findActivePromotions(LocalDateTime.now(clock)));
        return "public/home";
    }
}
