package com.cuncung.controller.admin;

import com.cuncung.entity.enums.RoleName;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.service.ReportService;
import com.cuncung.service.ReportService.FinancialReportSummary;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller trang Tổng quan Quản trị hệ thống (/admin/dashboard).
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final AppointmentRepository appointmentRepository;
    private final ReportService reportService;
    private final Clock clock;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate today = LocalDate.now(clock);
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        FinancialReportSummary monthlySummary = reportService.getFinancialSummary(firstDayOfMonth, today);

        model.addAttribute("totalCustomers", userRepository.countByRole_Name(RoleName.ROLE_CUSTOMER));
        model.addAttribute("totalDoctors", userRepository.countByRole_Name(RoleName.ROLE_DOCTOR));
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalAppointments", appointmentRepository.count());
        model.addAttribute("monthlySummary", monthlySummary);
        model.addAttribute("lowStockProducts", productRepository.findByStockQuantityLessThanEqualOrderByStockQuantityAsc(5));
        model.addAttribute("recentOrders", orderRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("recentAppointments", appointmentRepository.findAllByOrderByStartAtDesc().stream().limit(8).toList());
        return "admin/dashboard";
    }
}
