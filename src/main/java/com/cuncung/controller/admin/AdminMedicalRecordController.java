package com.cuncung.controller.admin;

import com.cuncung.entity.MedicalRecord;
import com.cuncung.repository.MedicalRecordRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller tra cứu Hồ sơ bệnh án toàn phòng khám dành cho Quản trị viên (/admin/medical-records).
 */
@Controller
@RequestMapping("/admin/medical-records")
@RequiredArgsConstructor
public class AdminMedicalRecordController {

    private final MedicalRecordRepository medicalRecordRepository;

    @GetMapping
    public String listMedicalRecords(
            @RequestParam(name = "q", required = false) String keyword,
            Model model) {

        List<MedicalRecord> records = medicalRecordRepository.findAllByOrderByCreatedAtDesc();
        if (keyword != null && !keyword.isBlank()) {
            String normalized = keyword.trim().toLowerCase(Locale.ROOT);
            records = records.stream()
                    .filter(r -> r.getCode().toLowerCase(Locale.ROOT).contains(normalized)
                            || r.getAppointment().getCode().toLowerCase(Locale.ROOT).contains(normalized)
                            || r.getAppointment().getPet().getName().toLowerCase(Locale.ROOT).contains(normalized)
                            || (r.getAppointment().getCustomer().getFullName() != null
                                    && r.getAppointment().getCustomer().getFullName().toLowerCase(Locale.ROOT).contains(normalized))
                            || r.getDiagnosis().toLowerCase(Locale.ROOT).contains(normalized))
                    .toList();
        }

        model.addAttribute("records", records);
        model.addAttribute("keyword", keyword);
        return "admin/medical-records";
    }
}

