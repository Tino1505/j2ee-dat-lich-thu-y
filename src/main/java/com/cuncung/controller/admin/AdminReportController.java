package com.cuncung.controller.admin;

import com.cuncung.service.ReportService;
import com.cuncung.service.ReportService.FinancialReportSummary;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller Báo cáo Doanh thu – Chi phí – Lợi nhuận ròng (/admin/reports).
 */
@Controller
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;
    private final Clock clock;

    @GetMapping
    public String showFinancialReport(
            @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            Model model) {

        LocalDate today = LocalDate.now(clock);
        LocalDate effectiveFrom = fromDate != null ? fromDate : today.minusDays(60);
        LocalDate effectiveTo = toDate != null ? toDate : today.plusDays(30);

        if (effectiveTo.isBefore(effectiveFrom)) {
            effectiveTo = effectiveFrom;
        }

        FinancialReportSummary report = reportService.getFinancialSummary(effectiveFrom, effectiveTo);
        model.addAttribute("report", report);
        model.addAttribute("fromDate", effectiveFrom);
        model.addAttribute("toDate", effectiveTo);
        return "admin/reports";
    }
}

