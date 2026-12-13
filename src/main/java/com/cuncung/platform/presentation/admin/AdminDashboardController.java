package com.cuncung.platform.presentation.admin;

import com.cuncung.commerce.infrastructure.persistence.OrderRepository;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.reporting.application.ReportService;
import com.cuncung.reporting.application.ReportService.FinancialReportSummary;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

  private final UserRepository userRepository;
  private final PetRepository petRepository;
  private final ProductRepository productRepository;
  private final OrderRepository orderRepository;
  private final AppointmentRepository appointmentRepository;
  private final ReportService reportService;
  private final Clock clock;

  @GetMapping("/dashboard")
  public String dashboard(
      @RequestParam(name = "fromDate", required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fromDate,
      @RequestParam(name = "toDate", required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate toDate,
      Model model) {
    LocalDate today = LocalDate.now(clock);
    LocalDate firstDayOfMonth = today.withDayOfMonth(1);
    FinancialReportSummary monthlySummary =
        reportService.getFinancialSummary(firstDayOfMonth, today);

    if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
      LocalDate swap = fromDate;
      fromDate = toDate;
      toDate = swap;
    }
    final LocalDate effectiveFrom = fromDate;
    final LocalDate effectiveTo = toDate;

    List<Appointment> allAppointments =
        appointmentRepository.findAllByOrderByStartAtDesc().stream()
            .filter(
                a -> effectiveFrom == null || !a.getStartAt().toLocalDate().isBefore(effectiveFrom))
            .filter(a -> effectiveTo == null || !a.getStartAt().toLocalDate().isAfter(effectiveTo))
            .toList();

    long pendingAppointments =
        allAppointments.stream().filter(a -> a.getStatus() == AppointmentStatus.PENDING).count();
    long confirmedAppointments =
        allAppointments.stream().filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED).count();
    long completedAppointments =
        allAppointments.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
    long cancelledAppointments =
        allAppointments.stream()
            .filter(
                a ->
                    a.getStatus() == AppointmentStatus.CANCELLED
                        || a.getStatus() == AppointmentStatus.NO_SHOW)
            .count();

    model.addAttribute("totalCustomers", userRepository.countByRole_Name(RoleName.ROLE_CUSTOMER));
    model.addAttribute("totalPets", petRepository.count());
    model.addAttribute("totalDoctors", userRepository.countByRole_Name(RoleName.ROLE_DOCTOR));
    model.addAttribute("totalProducts", productRepository.count());
    model.addAttribute("totalAppointments", allAppointments.size());
    model.addAttribute("pendingAppointments", pendingAppointments);
    model.addAttribute("confirmedAppointments", confirmedAppointments);
    model.addAttribute("completedAppointments", completedAppointments);
    model.addAttribute("cancelledAppointments", cancelledAppointments);
    model.addAttribute("fromDate", effectiveFrom);
    model.addAttribute("toDate", effectiveTo);
    model.addAttribute("monthlySummary", monthlySummary);
    model.addAttribute(
        "lowStockProducts",
        productRepository.findByStockQuantityLessThanEqualOrderByStockQuantityAsc(5));
    model.addAttribute("recentOrders", orderRepository.findAllByOrderByCreatedAtDesc());
    model.addAttribute("recentAppointments", allAppointments.stream().limit(8).toList());
    return "admin/dashboard";
  }
}
