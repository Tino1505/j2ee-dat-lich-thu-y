package com.cuncung.controller.admin;

import com.cuncung.dto.request.DoctorCreateRequest;
import com.cuncung.dto.request.DoctorScheduleRequest;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.DoctorSchedule;
import com.cuncung.exception.BusinessException;
import com.cuncung.service.DoctorManagementService;
import com.cuncung.service.DoctorManagementService.ToggleAcceptingResult;
import com.cuncung.service.DoctorScheduleService;
import jakarta.validation.Valid;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
 * Hỗ trợ tìm kiếm, lọc theo chuyên khoa/trạng thái, sắp xếp, phân trang DB-level
 * và đăng ký lịch trực qua Modal.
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
    public String listDoctors(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            Model model) {

        if (!model.containsAttribute("doctorForm")) {
            model.addAttribute("doctorForm", new DoctorCreateRequest());
        }
        populateListModel(model, keyword, specialization, status, sortBy, sortDir, page, size);
        return "admin/doctors";
    }

    @PostMapping
    public String createDoctor(
            @Valid @ModelAttribute("doctorForm") DoctorCreateRequest doctorForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("openCreateModal", true);
            populateListModel(model, null, null, "all", "id", "asc", 0, 6);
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
            model.addAttribute("openCreateModal", true);
            populateListModel(model, null, null, "all", "id", "asc", 0, 6);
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
            redirectAttributes.addFlashAttribute("successMessage", "Đã đăng ký ca trực mới cho bác sĩ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/doctors";
    }

    private void populateListModel(
            Model model,
            String keyword,
            String specialization,
            String status,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        Page<DoctorProfile> doctorPage = doctorManagementService.searchDoctors(
                keyword, specialization, status, sortBy, sortDir, page, size);
        List<DoctorSchedule> allSchedules = doctorManagementService.listAllSchedules();

        // Nhóm ca trực đang hoạt động theo doctorId -> dayOfWeek (1..7) -> List<DoctorSchedule>
        Map<Long, Map<Integer, List<DoctorSchedule>>> schedulesByDoctorAndDay = new LinkedHashMap<>();
        for (DoctorSchedule sc : allSchedules) {
            if (!sc.isActive() || sc.getDoctor() == null) {
                continue;
            }
            schedulesByDoctorAndDay
                    .computeIfAbsent(sc.getDoctor().getId(), k -> new LinkedHashMap<>())
                    .computeIfAbsent(sc.getDayOfWeek(), k -> new ArrayList<>())
                    .add(sc);
        }

        model.addAttribute("doctorPage", doctorPage);
        model.addAttribute("doctors", doctorPage.getContent());
        model.addAttribute("specialties", doctorManagementService.listSpecializations());
        model.addAttribute("dayNames", DAY_NAMES);
        model.addAttribute("schedules", allSchedules);
        model.addAttribute("schedulesByDoctorAndDay", schedulesByDoctorAndDay);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("selectedSpecialization", specialization != null ? specialization.trim() : "");
        model.addAttribute("selectedStatus", status != null ? status : "all");
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("pageSize", doctorPage.getSize());
    }
}
