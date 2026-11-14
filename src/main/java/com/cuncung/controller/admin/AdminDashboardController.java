package com.cuncung.controller.admin;

import com.cuncung.entity.enums.RoleName;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.UserRepository;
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

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalCustomers", userRepository.countByRole_Name(RoleName.ROLE_CUSTOMER));
        model.addAttribute("totalDoctors", userRepository.countByRole_Name(RoleName.ROLE_DOCTOR));
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("lowStockProducts", productRepository.findByStockQuantityLessThanEqualOrderByStockQuantityAsc(5));
        model.addAttribute("recentOrders", orderRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("totalAppointments", appointmentRepository.count());
        return "admin/dashboard";
    }
}

