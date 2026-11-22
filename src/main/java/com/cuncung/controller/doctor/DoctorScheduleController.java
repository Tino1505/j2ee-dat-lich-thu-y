package com.cuncung.controller.doctor;

import com.cuncung.dto.request.DoctorScheduleRequest;
import com.cuncung.dto.request.TimeOffRequest;
import com.cuncung.dto.response.TimeSlotView;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AvailabilityService;
import com.cuncung.service.DoctorScheduleService;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
 * Controller quản lý Ca trực trong tuần và Đăng ký ngày nghỉ của Bác sĩ (/doctor/schedule).
 */
@Controller
@RequestMapping("/doctor/schedule")
@RequiredArgsConstructor
public class DoctorScheduleController {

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

    private final CurrentUser currentUser;
    private final DoctorProfileRepository doctorProfileRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final AvailabilityService availabilityService;
    private final DoctorScheduleService doctorScheduleService;
    private final Clock clock;

    @GetMapping
    public String viewSchedule(
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selectedDate,
            Model model) {
        DoctorProfile doctor = requireCurrentDoctor();
        TimeOffRequest form = new TimeOffRequest();
        LocalDateTime tomorrowMorning = LocalDateTime.now(clock)
                .plusDays(1)
                .withHour(8)
                .withMinute(0)
                .truncatedTo(ChronoUnit.MINUTES);
        form.setStartAt(tomorrowMorning);
        form.setEndAt(tomorrowMorning.plusHours(4));

        LocalDate previewDate = selectedDate != null ? selectedDate : LocalDate.now(clock);
        populateScheduleModel(model, doctor, form, previewDate);
        return "doctor/schedule";
    }

    @PostMapping("/time-offs")
    public String createTimeOff(
            @Valid @ModelAttribute("timeOffForm") TimeOffRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        LocalDate previewDate = LocalDate.now(clock);
        if (bindingResult.hasErrors()) {
            populateScheduleModel(model, doctor, form, previewDate);
            return "doctor/schedule";
        }

        try {
            doctorScheduleService.addTimeOff(doctor.getId(), form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã đăng ký khoảng thời gian nghỉ thành công. Hệ thống đã khóa các khung giờ tương ứng.");
            return "redirect:/doctor/schedule";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateScheduleModel(model, doctor, form, previewDate);
            return "doctor/schedule";
        }
    }

    @PostMapping("/time-offs/{id}/delete")
    public String deleteTimeOff(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            doctorScheduleService.deleteTimeOff(id, doctor.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa lịch nghỉ và mở lại khung giờ khám.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/schedule";
    }

    @PostMapping("/shifts")
    public String createSchedule(
            @Valid @ModelAttribute("scheduleForm") DoctorScheduleRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        LocalDate previewDate = LocalDate.now(clock);
        if (bindingResult.hasErrors()) {
            populateScheduleModel(model, doctor, defaultTimeOffForm(), previewDate);
            return "doctor/schedule";
        }

        try {
            doctorScheduleService.addSchedule(doctor.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã đăng ký ca làm việc mới thành công.");
            return "redirect:/doctor/schedule";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/doctor/schedule";
        }
    }

    @PostMapping("/shifts/{id}/toggle")
    public String toggleSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        DoctorProfile doctor = requireCurrentDoctor();
        try {
            doctorScheduleService.toggleScheduleActive(id, doctor.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái ca làm việc.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/schedule";
    }

    @PostMapping("/shifts/{id}/delete")
    public String deleteSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        DoctorProfile doctor = requireCurrentDoctor();
        try {
            doctorScheduleService.deleteSchedule(id, doctor.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa ca làm việc.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/schedule";
    }

    @PostMapping("/toggle-accepting")
    public String toggleAccepting(RedirectAttributes redirectAttributes) {
        DoctorProfile doctor = requireCurrentDoctor();
        doctorScheduleService.toggleAcceptingAppointments(doctor.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái nhận lịch khám mới.");
        return "redirect:/doctor/schedule";
    }

    private TimeOffRequest defaultTimeOffForm() {
        TimeOffRequest form = new TimeOffRequest();
        LocalDateTime tomorrowMorning = LocalDateTime.now(clock)
                .plusDays(1)
                .withHour(8)
                .withMinute(0)
                .truncatedTo(ChronoUnit.MINUTES);
        form.setStartAt(tomorrowMorning);
        form.setEndAt(tomorrowMorning.plusHours(4));
        return form;
    }

    private void populateScheduleModel(Model model, DoctorProfile doctor, TimeOffRequest form, LocalDate previewDate) {
        Long sampleVetServiceId = serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc().stream()
                .filter(s -> s.getServiceType() == ServiceType.VET_EXAM)
                .map(ServiceItem::getId)
                .findFirst()
                .orElse(null);

        List<TimeSlotView> dailySlots = sampleVetServiceId != null
                ? availabilityService.getSlotsForDate(sampleVetServiceId, doctor.getId(), previewDate)
                : List.of();

        long bookedSlotCount = dailySlots.stream()
                .filter(s -> !s.available() && s.reason() != null && s.reason().contains("Đã có lịch"))
                .count();
        long availableSlotCount = dailySlots.stream()
                .filter(TimeSlotView::available)
                .count();

        if (!model.containsAttribute("scheduleForm")) {
            DoctorScheduleRequest defaultShift = new DoctorScheduleRequest();
            defaultShift.setDayOfWeek(1);
            defaultShift.setStartTime(LocalTime.of(8, 0));
            defaultShift.setEndTime(LocalTime.of(12, 0));
            model.addAttribute("scheduleForm", defaultShift);
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("dayNames", DAY_NAMES);
        model.addAttribute("schedules", doctorScheduleService.getSchedulesByDoctor(doctor.getId()));
        model.addAttribute("timeOffs", doctorScheduleService.getTimeOffsByDoctor(doctor.getId()));
        model.addAttribute("timeOffForm", form);
        model.addAttribute("previewDate", previewDate);
        model.addAttribute("dailySlots", dailySlots);
        model.addAttribute("bookedSlotCount", bookedSlotCount);
        model.addAttribute("availableSlotCount", availableSlotCount);
    }

    private DoctorProfile requireCurrentDoctor() {
        User user = currentUser.requireUser();
        return doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
    }
}

