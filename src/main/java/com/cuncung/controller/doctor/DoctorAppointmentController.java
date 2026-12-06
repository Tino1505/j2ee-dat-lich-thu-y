package com.cuncung.controller.doctor;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.request.GuestBookingRequest;
import com.cuncung.dto.request.MedicalRecordRequest;
import com.cuncung.dto.request.PetRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.Pet;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.RoleName;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AppointmentQueryService;
import com.cuncung.service.AppointmentQueryService.DoctorAppointmentCounts;
import com.cuncung.service.AppointmentService;
import com.cuncung.service.GuestBookingService;
import com.cuncung.service.MedicalRecordService;
import com.cuncung.service.PetService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Lịch khám được phân công cho Bác sĩ (/doctor/appointments),
 * đặt lịch giúp khách qua Modal (tìm khách có sẵn hoặc tạo mới) và lập/cập nhật Hồ sơ bệnh án.
 */
@Controller
@RequestMapping("/doctor/appointments")
@RequiredArgsConstructor
public class DoctorAppointmentController {

    private final CurrentUser currentUser;
    private final DoctorProfileRepository doctorProfileRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;
    private final PetService petService;
    private final AppointmentService appointmentService;
    private final GuestBookingService guestBookingService;
    private final AppointmentQueryService appointmentQueryService;
    private final MedicalRecordService medicalRecordService;
    private final Clock clock;

    public record PetOptionDto(Long id, String name, String speciesLabel, String breed) {}

    public record CustomerLookupDto(Long id, String fullName, String phone, String email, List<PetOptionDto> pets) {}

    @GetMapping
    public String listAppointments(
            @RequestParam(name = "status", required = false) AppointmentStatus statusFilter,
            @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(name = "allDates", defaultValue = "false") boolean allDates,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "openBookModal", defaultValue = "false") boolean openBookModal,
            @RequestParam(defaultValue = "startAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        DoctorProfile doctor = requireCurrentDoctor();
        LocalDate today = LocalDate.now(clock);

        // Tính sẵn các mốc ngày nhanh (Hôm nay, Ngày mai, Tuần này, Tháng này)
        LocalDate tomorrow = today.plusDays(1);
        LocalDate weekStart = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate weekEnd = today.with(java.time.DayOfWeek.SUNDAY);
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        // Mặc định khi mở trang lần đầu -> lọc theo ngày hôm nay (Từ ngày = today, Đến ngày = today)
        boolean hasOtherFilter = statusFilter != null || (keyword != null && !keyword.isBlank());
        LocalDate effectiveFrom = fromDate;
        LocalDate effectiveTo = toDate;
        if (effectiveFrom == null && effectiveTo == null && !allDates && !hasOtherFilter) {
            effectiveFrom = today;
            effectiveTo = today;
        }

        String activeDatePreset = "custom";
        if (effectiveFrom == null && effectiveTo == null) {
            activeDatePreset = "all";
        } else if (today.equals(effectiveFrom) && today.equals(effectiveTo)) {
            activeDatePreset = "today";
        } else if (tomorrow.equals(effectiveFrom) && tomorrow.equals(effectiveTo)) {
            activeDatePreset = "tomorrow";
        } else if (weekStart.equals(effectiveFrom) && weekEnd.equals(effectiveTo)) {
            activeDatePreset = "week";
        } else if (monthStart.equals(effectiveFrom) && monthEnd.equals(effectiveTo)) {
            activeDatePreset = "month";
        }

        DoctorAppointmentCounts counts = appointmentQueryService.getDoctorCounts(doctor.getId(), today);
        Page<Appointment> appointmentPage = appointmentQueryService.searchDoctorAppointments(
                doctor.getId(), statusFilter, effectiveFrom, effectiveTo, keyword, sortBy, sortDir, page, size);

        model.addAttribute("doctor", doctor);
        model.addAttribute("today", today);
        model.addAttribute("tomorrow", tomorrow);
        model.addAttribute("weekStart", weekStart);
        model.addAttribute("weekEnd", weekEnd);
        model.addAttribute("monthStart", monthStart);
        model.addAttribute("monthEnd", monthEnd);
        model.addAttribute("activeDatePreset", activeDatePreset);
        model.addAttribute("minBookingDate", today);
        model.addAttribute("maxBookingDate", today.plusDays(30));
        model.addAttribute("vetServices", serviceItemRepository.findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM));
        model.addAttribute("speciesList", Species.values());
        model.addAttribute("openBookModal", openBookModal);
        model.addAttribute("todayCount", counts.today());
        model.addAttribute("pendingCount", counts.pending());
        model.addAttribute("confirmedCount", counts.confirmed());
        model.addAttribute("appointmentPage", appointmentPage);
        model.addAttribute("appointments", appointmentPage.getContent());
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("fromDate", effectiveFrom);
        model.addAttribute("toDate", effectiveTo);
        model.addAttribute("allDates", effectiveFrom == null && effectiveTo == null);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "doctor/appointments";
    }

    /**
     * AJAX tìm kiếm khách hàng (tên, SĐT, email) kèm danh sách thú cưng cho Modal Đặt lịch giúp khách.
     */
    @GetMapping("/customers/search")
    @ResponseBody
    public List<CustomerLookupDto> searchCustomersForBooking(
            @RequestParam(name = "q", required = false) String query) {

        requireCurrentDoctor();
        List<User> customers = userRepository
                .searchUsers(RoleName.ROLE_CUSTOMER, query != null ? query.trim() : null, PageRequest.of(0, 12))
                .getContent();

        return customers.stream()
                .map(c -> {
                    List<PetOptionDto> pets = petService.findMyPets(c.getId()).stream()
                            .map(p -> new PetOptionDto(
                                    p.getId(),
                                    p.getName(),
                                    p.getSpecies() != null ? p.getSpecies().getDisplayName() : "",
                                    p.getBreed()))
                            .toList();
                    return new CustomerLookupDto(c.getId(), c.getFullName(), c.getPhone(), c.getEmail(), pets);
                })
                .toList();
    }

    /**
     * Bác sĩ đặt lịch giúp khách từ Modal (hỗ trợ chọn khách đã tồn tại HOẶC tạo mới khách hàng & thú cưng).
     */
    @PostMapping("/book-for-customer")
    public String bookForCustomerFromModal(
            @RequestParam(name = "mode", defaultValue = "existing") String mode,
            @RequestParam(name = "customerId", required = false) Long customerId,
            @RequestParam(name = "petId", required = false) Long petId,
            @RequestParam(name = "guestFullName", required = false) String guestFullName,
            @RequestParam(name = "guestPhone", required = false) String guestPhone,
            @RequestParam(name = "guestEmail", required = false) String guestEmail,
            @RequestParam(name = "petName", required = false) String petName,
            @RequestParam(name = "petSpecies", required = false) Species petSpecies,
            @RequestParam(name = "petBreed", required = false) String petBreed,
            @RequestParam(name = "petWeightKg", required = false) BigDecimal petWeightKg,
            @RequestParam(name = "serviceId", required = false) Long serviceId,
            @RequestParam(name = "bookingDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
            @RequestParam(name = "startTime", required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime startTime,
            @RequestParam(name = "customerNote", required = false) String customerNote,
            RedirectAttributes redirectAttributes) {

        User staffUser = currentUser.requireUser();
        DoctorProfile doctor = requireCurrentDoctor();

        if (serviceId == null || bookingDate == null || startTime == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn đầy đủ dịch vụ khám, ngày hẹn và khung giờ trống.");
            return "redirect:/doctor/appointments?openBookModal=true";
        }

        try {
            Appointment created;
            if ("new".equalsIgnoreCase(mode)) {
                if (guestFullName == null || guestFullName.isBlank()
                        || guestPhone == null || !guestPhone.trim().matches("^0\\d{9}$")
                        || guestEmail == null || guestEmail.isBlank()
                        || petName == null || petName.isBlank()
                        || petSpecies == null) {
                    throw new BusinessException("Vui lòng nhập đầy đủ họ tên, SĐT (10 số bắt đầu bằng 0), email và thông tin thú cưng.");
                }
                GuestBookingRequest guestReq = new GuestBookingRequest();
                guestReq.setGuestFullName(guestFullName.trim());
                guestReq.setGuestPhone(guestPhone.trim());
                guestReq.setGuestEmail(guestEmail.trim());
                guestReq.setPetName(petName.trim());
                guestReq.setPetSpecies(petSpecies);
                guestReq.setPetBreed(petBreed);
                guestReq.setPetWeightKg(petWeightKg);
                guestReq.setServiceId(serviceId);
                guestReq.setDoctorId(doctor.getId());
                guestReq.setBookingDate(bookingDate);
                guestReq.setStartTime(startTime);
                guestReq.setCustomerNote(customerNote);

                created = guestBookingService.bookByStaffForNewCustomer(staffUser.getId(), doctor.getId(), guestReq);
            } else {
                if (customerId == null) {
                    throw new BusinessException("Vui lòng tìm và chọn khách hàng trong hệ thống (hoặc chuyển sang tạo khách mới).");
                }
                Long resolvedPetId = petId;
                if (resolvedPetId == null) {
                    if (petName == null || petName.isBlank() || petSpecies == null) {
                        throw new BusinessException("Vui lòng chọn thú cưng của khách hoặc nhập nhanh tên & loài thú cưng mới.");
                    }
                    PetRequest quickPet = new PetRequest();
                    quickPet.setName(petName.trim());
                    quickPet.setSpecies(petSpecies);
                    quickPet.setBreed(petBreed);
                    quickPet.setWeightKg(petWeightKg);
                    quickPet.setGender(PetGender.UNKNOWN);
                    Pet createdPet = petService.createPet(customerId, quickPet);
                    resolvedPetId = createdPet.getId();
                }

                BookingRequest bookingReq = new BookingRequest();
                bookingReq.setPetId(resolvedPetId);
                bookingReq.setServiceId(serviceId);
                bookingReq.setDoctorId(doctor.getId());
                bookingReq.setBookingDate(bookingDate);
                bookingReq.setStartTime(startTime);
                bookingReq.setCustomerNote(customerNote);

                created = appointmentService.bookByStaffForCustomer(staffUser.getId(), customerId, bookingReq);
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã đặt lịch giúp khách thành công! Mã lịch: " + created.getCode() + " (Đã xác nhận – CONFIRMED).");
            return "redirect:/doctor/appointments/" + created.getId();
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/doctor/appointments?openBookModal=true";
        }
    }

    @GetMapping("/{id}")
    public String appointmentDetail(@PathVariable Long id, Model model) {
        DoctorProfile doctor = requireCurrentDoctor();
        Appointment appointment = appointmentService.requireDoctorAppointment(id, doctor.getId());

        Optional<MedicalRecord> existingRecord = medicalRecordRepository.findByAppointment_Id(appointment.getId());
        MedicalRecordRequest form = new MedicalRecordRequest();
        if (existingRecord.isPresent()) {
            MedicalRecord r = existingRecord.get();
            form.setWeightKg(r.getWeightKg());
            form.setTemperatureC(r.getTemperatureC());
            form.setSymptoms(r.getSymptoms());
            form.setDiagnosis(r.getDiagnosis());
            form.setTreatment(r.getTreatment());
            form.setNotes(r.getNotes());
            form.setFollowUpDate(r.getFollowUpDate());
        } else if (appointment.getPet() != null && appointment.getPet().getWeightKg() != null) {
            form.setWeightKg(appointment.getPet().getWeightKg());
        }

        populateDetailModel(model, doctor, appointment, existingRecord.orElse(null), form);
        return "doctor/appointment-detail";
    }

    @PostMapping("/{id}/confirm")
    public String confirmAppointment(
            @PathVariable Long id,
            @RequestParam(name = "returnTo", required = false) String returnTo,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            Appointment apt = appointmentService.confirmByDoctor(id, doctor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã xác nhận lịch khám " + apt.getCode() + " thành công.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        if ("list".equalsIgnoreCase(returnTo)) {
            return "redirect:/doctor/appointments";
        }
        return "redirect:/doctor/appointments/" + id;
    }

    @PostMapping("/{id}/no-show")
    public String markNoShow(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            Appointment apt = appointmentService.markNoShowByDoctor(id, doctor.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã đánh dấu khách vắng mặt (NO_SHOW) cho lịch khám " + apt.getCode() + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/appointments/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            @RequestParam(name = "cancelReason", required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        try {
            Appointment apt = appointmentService.cancelByDoctor(id, doctor.getId(), cancelReason);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã hủy lịch khám " + apt.getCode() + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/appointments/" + id;
    }

    @PostMapping("/{id}/medical-record")
    public String saveMedicalRecord(
            @PathVariable Long id,
            @Valid @ModelAttribute("recordForm") MedicalRecordRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        DoctorProfile doctor = requireCurrentDoctor();
        Appointment appointment = appointmentService.requireDoctorAppointment(id, doctor.getId());
        MedicalRecord existingRecord = medicalRecordRepository.findByAppointment_Id(appointment.getId()).orElse(null);

        if (bindingResult.hasErrors()) {
            populateDetailModel(model, doctor, appointment, existingRecord, form);
            return "doctor/appointment-detail";
        }

        try {
            MedicalRecord saved = medicalRecordService.saveOrUpdateByDoctor(id, doctor.getId(), form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã lưu hồ sơ bệnh án " + saved.getCode()
                            + " và cập nhật trạng thái lịch khám thành Hoàn thành (COMPLETED).");
            return "redirect:/doctor/appointments/" + id;
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateDetailModel(model, doctor, appointment, existingRecord, form);
            return "doctor/appointment-detail";
        }
    }

    private void populateDetailModel(
            Model model,
            DoctorProfile doctor,
            Appointment appointment,
            MedicalRecord existingRecord,
            MedicalRecordRequest form) {

        List<MedicalRecord> petHistory = medicalRecordService.getRecordsByPet(appointment.getPet().getId());
        model.addAttribute("doctor", doctor);
        model.addAttribute("appointment", appointment);
        model.addAttribute("existingRecord", existingRecord);
        model.addAttribute("recordForm", form);
        model.addAttribute("petHistory", petHistory);
    }

    private DoctorProfile requireCurrentDoctor() {
        User user = currentUser.requireUser();
        return doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
    }
}
