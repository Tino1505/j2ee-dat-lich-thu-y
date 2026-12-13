package com.cuncung.clinical.presentation.doctor;

import com.cuncung.clinical.application.MedicalRecordService;
import com.cuncung.clinical.domain.MedicalRecord;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/doctor/history")
@RequiredArgsConstructor
public class MedicalRecordController {

  private final CurrentUser currentUser;
  private final DoctorProfileRepository doctorProfileRepository;
  private final MedicalRecordService medicalRecordService;

  @GetMapping
  public String listHistory(
      @RequestParam(name = "q", required = false) String keyword, Model model) {

    User user = currentUser.requireUser();
    DoctorProfile doctor =
        doctorProfileRepository
            .findByUser_Id(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

    List<MedicalRecord> records = medicalRecordService.getRecordsByDoctor(doctor.getId());
    if (keyword != null && !keyword.isBlank()) {
      String normalized = keyword.trim().toLowerCase(Locale.ROOT);
      records =
          records.stream()
              .filter(
                  r ->
                      r.getCode().toLowerCase(Locale.ROOT).contains(normalized)
                          || r.getAppointment()
                              .getCode()
                              .toLowerCase(Locale.ROOT)
                              .contains(normalized)
                          || r.getAppointment()
                              .getPet()
                              .getName()
                              .toLowerCase(Locale.ROOT)
                              .contains(normalized)
                          || (r.getAppointment().getCustomer().getFullName() != null
                              && r.getAppointment()
                                  .getCustomer()
                                  .getFullName()
                                  .toLowerCase(Locale.ROOT)
                                  .contains(normalized))
                          || (r.getAppointment().getCustomer().getPhone() != null
                              && r.getAppointment().getCustomer().getPhone().contains(normalized))
                          || r.getDiagnosis().toLowerCase(Locale.ROOT).contains(normalized))
              .toList();
    }

    model.addAttribute("doctor", doctor);
    model.addAttribute("keyword", keyword);
    model.addAttribute("records", records);
    return "doctor/history";
  }
}
