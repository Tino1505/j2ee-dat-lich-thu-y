package com.cuncung.clinical.presentation.admin;

import com.cuncung.clinical.domain.MedicalRecord;
import com.cuncung.scheduling.application.AppointmentQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/medical-records")
@RequiredArgsConstructor
public class AdminMedicalRecordController {

  private final AppointmentQueryService appointmentQueryService;

  @GetMapping
  public String listMedicalRecords(
      @RequestParam(name = "q", required = false) String keyword,
      @RequestParam(defaultValue = "createdAt") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      Model model) {

    Page<MedicalRecord> recordPage =
        appointmentQueryService.searchAdminMedicalRecords(keyword, sortBy, sortDir, page, size);

    model.addAttribute("recordPage", recordPage);
    model.addAttribute("records", recordPage.getContent());
    model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
    model.addAttribute("sortBy", sortBy);
    model.addAttribute("sortDir", sortDir);
    return "admin/medical-records";
  }
}
