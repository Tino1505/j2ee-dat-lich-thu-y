package com.cuncung.controller.admin;

import com.cuncung.dto.request.DoctorCreateRequest;
import com.cuncung.dto.request.DoctorScheduleRequest;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.exception.BusinessException;
import com.cuncung.service.DoctorManagementService;
import com.cuncung.service.DoctorManagementService.ToggleAcceptingResult;
import com.cuncung.service.DoctorScheduleService;
import jakarta.validation.Valid;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Đội ngũ Bác sĩ thú y & Ca trực (/admin/doctors).
 * Toàn bộ nghiệp vụ tạo/cập nhật bác sĩ được xử lý ở tầng DoctorManagementService.
 */
@Controller
@RequestMapping("/admin/doctors")
@RequiredArgsConstructor
public class AdminDoctorController {

    private static final Map<Integer, String> DAY_NAMES = new LinkedHashMap<>();

    static {
        DAY_NAMES.put(1, "Thứ Hai");
        DAY_NAMES.put(2, "Thứ Ba");
        DAY_NAMES.put(3, "Thứ Tư");
        DAY_NAMES.put(4, "Thứ Năm");
        DAY_NAMES.put(5, "Thứ Sáu");
        DAY_NAMES.put(6, "Thứ Bảy");
        DAY_NAMES.put(7, "Chủ Nhật");
    }

    private final DoctorManagementService doctorManagementService;
    private final DoctorScheduleService doctorScheduleService;

    @GetMapping
    public String listDoctors(Model model) {
        if (!model.containsAttribute("doctorForm")) {
            model.addAttribute("doctorForm", new DoctorCreateRequest());
        }
        populateListModel(model);
        return "admin/doctors";
    }

    @PostMapping
    public String createDoctor(
            @Valid @ModelAttribute("doctorForm") DoctorCreateRequest doctorForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            populateListModel(model);
            return "admin/doctors";
        }

        try {
            DoctorProfile savedDoctor = doctorManagementService.createDoctor(doctorForm);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã tạo tài khoản Bác sĩ '" + savedDoctor.getUser().getFullName()
                            + "' kèm lịch trực mặc định Thứ 2 – Thứ 7.");
            return "redirect:/admin/doctors";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateListModel(model);
            return "admin/doctors";
        }
    }

    @PostMapping("/{id}/toggle-accepting")
    public String toggleDoctorAccepting(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        ToggleAcceptingResult result = doctorManagementService.toggleDoctorAccepting(id);
        if (!result.accepting() && result.upcomingCount() > 0) {
            redirectAttributes.addFlashAttribute(
                    "warningMessage",
                    "Đã tạm ngưng nhận lịch mới cho " + result.doctor().getUser().getFullName()
                            + ". Lưu ý: bác sĩ vẫn còn " + result.upcomingCount() + " lịch khám sắp tới cần xử lý.");
            return "redirect:/admin/doctors";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật trạng thái nhận lịch của " + result.doctor().getUser().getFullName() + ".");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/{id}/update")
    public String updateDoctor(
            @PathVariable Long id,
            @RequestParam("fullName") String fullName,
            @RequestParam("phone") String phone,
            @RequestParam("specialization") String specialization,
            @RequestParam("yearsOfExperience") Integer yearsOfExperience,
            @RequestParam(name = "bio", required = false) String bio,
            RedirectAttributes redirectAttributes) {

        try {
            DoctorProfile updated = doctorManagementService.updateDoctor(
                    id, fullName, phone, specialization, yearsOfExperience, bio);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã cập nhật thông tin hồ sơ Bác sĩ '" + updated.getUser().getFullName() + "' thành công.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/doctors";
    }

    @PostMapping("/{id}/schedules")
    public String addDoctorShift(
            @PathVariable Long id,
            @RequestParam("dayOfWeek") Integer dayOfWeek,
            @RequestParam("startTime") LocalTime startTime,
            @RequestParam("endTime") LocalTime endTime,
            RedirectAttributes redirectAttributes) {

        DoctorScheduleRequest request = new DoctorScheduleRequest();
        request.setDayOfWeek(dayOfWeek);
        request.setStartTime(startTime);
        request.setEndTime(endTime);

        try {
            doctorScheduleService.addSchedule(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm ca trực mới cho bác sĩ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/doctors";
    }

    private void populateListModel(Model model) {
        model.addAttribute("doctors", doctorManagementService.listAllDoctors());
        model.addAttribute("dayNames", DAY_NAMES);
        model.addAttribute("schedules", doctorManagementService.listAllSchedules());
    }
}
