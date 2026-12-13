package com.cuncung.operations.presentation.admin;

import com.cuncung.billing.application.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.application.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.application.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.application.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.application.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.operations.application.*;
import com.cuncung.platform.application.*;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.reporting.application.*;
import com.cuncung.scheduling.application.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class OperationsController {
  private final OperationsService operations;
  private final com.cuncung.operations.application.ActivityService activityService;
  private final CurrentUser currentUser;
  private final Clock clock;
  private final ClinicBillingService billing;
  private final ContactVerificationService verification;
  private final AppointmentService appointments;
  private final AuditEventRepository audits;
  private final UserRepository users;

  @GetMapping("/admin/operations")
  @PreAuthorize("hasRole('ADMIN')")
  public String admin(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      Model model) {
    LocalDate day = date == null ? LocalDate.now(clock) : date;
    model.addAttribute("day", day);
    model.addAttribute("snapshot", operations.day(day, null));
    model.addAttribute("events", audits.findTop50ByOrderByIdDesc());
    model.addAttribute(
        "unverified",
        users
            .searchUsers(
                com.cuncung.identity.domain.RoleName.ROLE_CUSTOMER,
                null,
                org.springframework.data.domain.PageRequest.of(0, 100))
            .stream()
            .filter(u -> !u.isPhoneVerified())
            .toList());
    model.addAttribute("isAdmin", true);
    return "admin/operations";
  }

  @GetMapping("/doctor/operations")
  @PreAuthorize("hasRole('DOCTOR')")
  public String doctor(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      Model model) {
    LocalDate day = date == null ? LocalDate.now(clock) : date;
    model.addAttribute("day", day);
    model.addAttribute("snapshot", operations.day(day, currentUser.requireUserId()));
    model.addAttribute("isAdmin", false);
    return "doctor/operations";
  }

  @PostMapping("/admin/operations/{id}/collect")
  @PreAuthorize("hasRole('ADMIN')")
  public String collect(@PathVariable Long id, RedirectAttributes flash) {
    try {
      billing.collect(id, currentUser.requireUserId());
      flash.addFlashAttribute("successMessage", "Đã ghi nhận thu tiền.");
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/operations";
  }

  @PostMapping("/admin/operations/{id}/refund")
  @PreAuthorize("hasRole('ADMIN')")
  public String refund(
      @PathVariable Long id, @RequestParam String reason, RedirectAttributes flash) {
    try {
      billing.refund(id, reason);
      flash.addFlashAttribute("successMessage", "Đã ghi nhận hoàn tiền.");
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/operations";
  }

  @PostMapping("/admin/operations/users/{id}/verify")
  @PreAuthorize("hasRole('ADMIN')")
  public String verify(@PathVariable Long id, @RequestParam String note, RedirectAttributes flash) {
    try {
      verification.verifyAtDesk(id, note);
      flash.addFlashAttribute("successMessage", "Đã xác nhận liên hệ.");
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/operations";
  }

  @GetMapping("/admin/activity")
  @PreAuthorize("hasRole('ADMIN')")
  public String activity(Model model) {
    model.addAttribute("activities", activityService.recent());
    return "admin/activity";
  }
}
