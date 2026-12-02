package com.cuncung.controller.customer;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.response.TimeSlotView;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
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

        return populateBookingModel(serviceId, doctorId, petId, bookingDate, model);
    }

    @PostMapping("/booking")
    public String submitBooking(
            @Valid @ModelAttribute("bookingRequest") BookingRequest bookingRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Vui lòng kiểm tra lại các trường thông tin đặt lịch: "
                            + bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return populateBookingModel(
                    bookingRequest.getServiceId(),
                    bookingRequest.getDoctorId(),
                    bookingRequest.getPetId(),
                    bookingRequest.getBookingDate(),
                    model);
        }

        try {
            Appointment saved = appointmentService.bookByCustomer(currentUser.requireUserId(), bookingRequest);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đặt lịch hẹn thành công! Mã lịch hẹn của bạn là " + saved.getCode() + ".");
            return "redirect:/customer/appointments";
        } catch (AccessDeniedBusinessException ex) {
            throw ex;
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/customer/booking?serviceId="
                    + (bookingRequest.getServiceId() != null ? bookingRequest.getServiceId() : "")
                    + "&doctorId=" + (bookingRequest.getDoctorId() != null ? bookingRequest.getDoctorId() : "")
                    + "&bookingDate=" + (bookingRequest.getBookingDate() != null ? bookingRequest.getBookingDate() : "");
        }
    }

    private String populateBookingModel(
            Long serviceId,
            Long doctorId,
            Long petId,
            LocalDate bookingDate,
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

        final Long finalDoctorId = selectedDoctorId;
        DoctorProfile selectedDoctor = doctors.stream()
                .filter(d -> d.getId().equals(finalDoctorId))
                .findFirst()
                .orElse(null);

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

        long availableSlotCount = slots.stream().filter(TimeSlotView::available).count();

        BookingRequest activeForm = (BookingRequest) model.getAttribute("bookingRequest");
        Pet selectedPet = myPets.stream()
                .filter(p -> activeForm != null && activeForm.getPetId() != null && p.getId().equals(activeForm.getPetId()))
                .findFirst()
                .orElse(myPets.isEmpty() ? null : myPets.getFirst());

        LocalDate today = LocalDate.now(clock);
        model.addAttribute("hideSidebar", true);
        model.addAttribute("user", user);
        model.addAttribute("minBookingDate", today);
        model.addAttribute("maxBookingDate", today.plusDays(30));
        model.addAttribute("pets", myPets);
        model.addAttribute("selectedPet", selectedPet);
        model.addAttribute("services", services);
        model.addAttribute("doctors", doctors);
        model.addAttribute("selectedService", selectedService);
        model.addAttribute("selectedDoctor", selectedDoctor);
        model.addAttribute("slots", slots);
        model.addAttribute("availableSlotCount", availableSlotCount);
        return "customer/booking";
    }

    @GetMapping("/appointments")
    public String myAppointments(
            @RequestParam(required = false) String filter,
            Model model) {
        Long userId = currentUser.requireUserId();
        List<Appointment> allAppointments = appointmentRepository.findByCustomer_IdOrderByStartAtDesc(userId);

        long upcomingCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING || a.getStatus() == AppointmentStatus.CONFIRMED)
                .count();
        long completedCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                .count();
        long cancelledCount = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.NO_SHOW)
                .count();

        String normalizedFilter = filter != null && !filter.isBlank() ? filter.trim().toLowerCase() : "all";
        List<Appointment> filtered = switch (normalizedFilter) {
            case "upcoming" -> allAppointments.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.PENDING || a.getStatus() == AppointmentStatus.CONFIRMED)
                    .toList();
            case "completed" -> allAppointments.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                    .toList();
            case "cancelled" -> allAppointments.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.NO_SHOW)
                    .toList();
            default -> allAppointments;
        };

        model.addAttribute("appointments", filtered);
        model.addAttribute("selectedFilter", normalizedFilter);
        model.addAttribute("totalCount", allAppointments.size());
        model.addAttribute("upcomingCount", upcomingCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("cancelledCount", cancelledCount);
        return "customer/appointments";
    }

    @GetMapping("/appointments/{id}")
    public String appointmentDetail(@PathVariable Long id, Model model) {
        Long userId = currentUser.requireUserId();
        Appointment appointment = appointmentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + id));
        if (!appointment.getCustomer().getId().equals(userId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền xem lịch hẹn của tài khoản khác.");
        }
        model.addAttribute("appointment", appointment);
        return "customer/appointment-detail";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelByCustomer(id, currentUser.requireUserId(), cancelReason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy lịch hẹn thành công.");
        } catch (AccessDeniedBusinessException ex) {
            throw ex;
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

    @GetMapping("/medical-records/{id}")
    public String medicalRecordDetail(@PathVariable Long id, Model model) {
        Long userId = currentUser.requireUserId();
        MedicalRecord record = medicalRecordRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ khám bệnh #" + id));
        if (!record.getAppointment().getCustomer().getId().equals(userId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền xem hồ sơ khám bệnh của khách hàng khác.");
        }
        model.addAttribute("record", record);
        return "customer/medical-record-detail";
    }
}

