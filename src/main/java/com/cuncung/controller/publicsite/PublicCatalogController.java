package com.cuncung.controller.publicsite;

import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.DoctorSchedule;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.DoctorScheduleRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.ServiceResourceRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final Map<Integer, String> SHORT_DAYS = Map.of(
            1, "T2", 2, "T3", 3, "T4", 4, "T5", 5, "T6", 6, "T7", 7, "CN"
    );

    private final ServiceItemRepository serviceItemRepository;
    private final ServiceResourceRepository serviceResourceRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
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

        List<DoctorProfile> doctors = doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc();
        Map<Long, String> doctorScheduleSummaries = new LinkedHashMap<>();
        for (DoctorProfile doc : doctors) {
            List<DoctorSchedule> activeShifts = doctorScheduleRepository
                    .findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doc.getId()).stream()
                    .filter(DoctorSchedule::isActive)
                    .toList();
            if (activeShifts.isEmpty()) {
                doctorScheduleSummaries.put(doc.getId(), "Đang cập nhật lịch trực");
            } else {
                String days = activeShifts.stream()
                        .map(DoctorSchedule::getDayOfWeek)
                        .distinct()
                        .sorted()
                        .map(d -> SHORT_DAYS.getOrDefault(d, "T" + d))
                        .collect(Collectors.joining(", "));
                LocalTime minStart = activeShifts.stream()
                        .map(DoctorSchedule::getStartTime)
                        .min(Comparator.naturalOrder()).orElse(LocalTime.of(8, 0));
                LocalTime maxEnd = activeShifts.stream()
                        .map(DoctorSchedule::getEndTime)
                        .max(Comparator.naturalOrder()).orElse(LocalTime.of(17, 30));
                doctorScheduleSummaries.put(
                        doc.getId(),
                        days + " · " + minStart.format(TIME_FMT) + "–" + maxEnd.format(TIME_FMT));
            }
        }

        model.addAttribute("services", allServices);
        model.addAttribute("vetServices", vetServices);
        model.addAttribute("groomingServices", groomingServices);
        model.addAttribute("doctors", doctors);
        model.addAttribute("doctorScheduleSummaries", doctorScheduleSummaries);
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

