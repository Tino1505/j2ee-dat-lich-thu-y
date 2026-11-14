package com.cuncung.controller.customer;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.response.TimeSlotView;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AppointmentService;
import com.cuncung.service.AvailabilityService;
import com.cuncung.service.PetService;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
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
 * Controller phục vụ Đặt lịch hẹn Khám bệnh & Spa Grooming (/customer/booking),
 * Danh sách lịch hẹn của khách (/customer/appointments) và Hồ sơ bệnh án (/customer/medical-records).
 */
@Controller
@RequestMapping("/customer")
@RequiredArgsConstructor
public class BookingController {

    private final CurrentUser currentUser;
    private final PetService petService;
    private final ServiceItemRepository serviceItemRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AvailabilityService availabilityService;
    private final AppointmentService appointmentService;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final Clock clock;

    @GetMapping("/booking")
    public String bookingPage(
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long petId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
            Model model) {

        User user = currentUser.requireUser();
        List<Pet> myPets = petService.findMyPets(user.getId());
        List<ServiceItem> services = serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc();
        List<DoctorProfile> doctors = doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc();

        LocalDate selectedDate = bookingDate != null ? bookingDate : LocalDate.now(clock).plusDays(1);
        Long selectedServiceId = serviceId != null
                ? serviceId
                : (services.isEmpty() ? null : services.getFirst().getId());

        ServiceItem selectedService = services.stream()
                .filter(s -> s.getId().equals(selectedServiceId))
                .findFirst()
                .orElse(null);

        Long selectedDoctorId = doctorId;
        if (selectedService != null && selectedService.getServiceType() == ServiceType.VET_EXAM && selectedDoctorId == null && !doctors.isEmpty()) {
            selectedDoctorId = doctors.getFirst().getId();
        }

        List<TimeSlotView> slots = selectedServiceId != null
                ? availabilityService.getSlotsForDate(selectedServiceId, selectedDoctorId, selectedDate)
                : List.of();

        if (!model.containsAttribute("bookingRequest")) {
            BookingRequest form = new BookingRequest();
            form.setPetId(petId != null ? petId : (myPets.isEmpty() ? null : myPets.getFirst().getId()));
            form.setServiceId(selectedServiceId);
            form.setDoctorId(selectedDoctorId);
            form.setBookingDate(selectedDate);
            slots.stream().filter(TimeSlotView::available).findFirst()
                    .ifPresent(firstSlot -> form.setStartTime(firstSlot.startTime()));
            model.addAttribute("bookingRequest", form);
        }

        model.addAttribute("user", user);
        model.addAttribute("pets", myPets);
        model.addAttribute("services", services);
        model.addAttribute("doctors", doctors);
        model.addAttribute("selectedService", selectedService);
        model.addAttribute("slots", slots);
        return "customer/booking";
    }

    @PostMapping("/booking")
    public String submitBooking(
            @Valid @ModelAttribute("bookingRequest") BookingRequest bookingRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return "redirect:/customer/booking";
        }

        try {
            Appointment saved = appointmentService.bookByCustomer(currentUser.requireUserId(), bookingRequest);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đặt lịch hẹn thành công! Mã lịch hẹn của bạn là " + saved.getCode() + ".");
            return "redirect:/customer/appointments";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/customer/booking?serviceId="
                    + (bookingRequest.getServiceId() != null ? bookingRequest.getServiceId() : "")
                    + "&doctorId=" + (bookingRequest.getDoctorId() != null ? bookingRequest.getDoctorId() : "")
                    + "&bookingDate=" + (bookingRequest.getBookingDate() != null ? bookingRequest.getBookingDate() : "");
        }
    }

    @GetMapping("/appointments")
    public String myAppointments(Model model) {
        Long userId = currentUser.requireUserId();
        model.addAttribute("appointments", appointmentRepository.findByCustomer_IdOrderByStartAtDesc(userId));
        return "customer/appointments";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelByCustomer(id, currentUser.requireUserId(), cancelReason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy lịch hẹn thành công.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/appointments";
    }

    @GetMapping("/medical-records")
    public String myMedicalRecords(Model model) {
        Long userId = currentUser.requireUserId();
        model.addAttribute("records", medicalRecordRepository.findByAppointment_Customer_IdOrderByCreatedAtDesc(userId));
        return "customer/medical-records";
    }
}

