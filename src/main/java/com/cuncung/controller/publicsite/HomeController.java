package com.cuncung.controller.publicsite;

import com.cuncung.entity.enums.ProductType;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.service.DatabaseInfoService;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller phục vụ Trang chủ (/) – hiển thị dữ liệu thực tế từ CunCungDB:
 * - Thú cưng đang bán (PET)
 * - Sản phẩm & Phụ kiện nổi bật (GOODS)
 * - Dịch vụ Khám bệnh thú y (VET_EXAM) & Spa Grooming (GROOMING)
 * - Đội ngũ Bác sĩ thú y & Mã khuyến mãi đang áp dụng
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
        model.addAttribute("db", databaseInfoService.getDatabaseInfo());
        model.addAttribute(
                "petListings",
                productRepository.findTop8ByProductTypeAndVisibleTrueOrderByCreatedAtDesc(ProductType.PET));
        model.addAttribute(
                "goodsProducts",
                productRepository.findTop8ByProductTypeAndVisibleTrueOrderByCreatedAtDesc(ProductType.GOODS));
        model.addAttribute(
                "services",
                serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc());
        model.addAttribute(
                "doctors",
                doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc());
        model.addAttribute(
                "promotions",
                promotionRepository.findActivePromotions(LocalDateTime.now(clock)));
        return "public/home";
    }
}
