package com.cuncung.controller.doctor;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.request.PetRequest;
import com.cuncung.dto.response.TimeSlotView;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.RoleName;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AppointmentService;
import com.cuncung.service.AvailabilityService;
import com.cuncung.service.PetService;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller cho phép Bác sĩ đặt lịch khám giúp khách hàng gọi điện thoại (BR-APT-20).
 * Lịch do Bác sĩ tạo sẽ được lưu thẳng ở trạng thái CONFIRMED và gắn vào ca trực của Bác sĩ.
 */
@Controller
@RequestMapping("/doctor/bookings")
@RequiredArgsConstructor
public class DoctorBookingController {

    private final CurrentUser currentUser;
    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final PetService petService;
    private final AvailabilityService availabilityService;
    private final AppointmentService appointmentService;
    private final Clock clock;

    @GetMapping("/new")
    public String showPhoneBookingForm(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(name = "customerId", required = false) Long customerId,
            @RequestParam(name = "serviceId", required = false) Long serviceId,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        DoctorProfile doctor = requireCurrentDoctor();
        LocalDate selectedDate = date != null ? date : LocalDate.now(clock).plusDays(1);

        List<ServiceItem> vetServices = serviceItemRepository
                .findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM);
        Long effectiveServiceId = serviceId != null
                ? serviceId
                : (vetServices.isEmpty() ? null : vetServices.get(0).getId());

        BookingRequest bookingForm = new BookingRequest();
        bookingForm.setServiceId(effectiveServiceId);
        bookingForm.setDoctorId(doctor.getId());
        bookingForm.setBookingDate(selectedDate);

        populatePhoneBookingModel(model, doctor, keyword, customerId, vetServices, bookingForm, new PetRequest());
        return "doctor/phone-booking";
    }

    @PostMapping("/quick-pet")
    public String quickAddCustomerPet(
            @RequestParam("customerId") Long customerId,
            @Valid @ModelAttribute("quickPetForm") PetRequest quickPetForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng nhập đầy đủ tên và loài thú cưng.");
            return "redirect:/doctor/bookings/new?customerId=" + customerId;
        }

        try {
            Pet created = petService.createPet(customerId, quickPetForm);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã thêm thú cưng '" + created.getName() + "' cho khách hàng. Bạn có thể chọn lịch khám ngay.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/doctor/bookings/new?customerId=" + customerId;
    }

    @PostMapping("/new")
    public String submitPhoneBooking(
            @RequestParam("customerId") Long customerId,
            @Valid @ModelAttribute("bookingForm") BookingRequest bookingForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        User staffUser = currentUser.requireUser();
        DoctorProfile doctor = requireCurrentDoctor();
        bookingForm.setDoctorId(doctor.getId());

        List<ServiceItem> vetServices = serviceItemRepository
                .findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM);

        if (bindingResult.hasErrors()) {
            populatePhoneBookingModel(model, doctor, null, customerId, vetServices, bookingForm, new PetRequest());
            return "doctor/phone-booking";
        }

        try {
            Appointment created = appointmentService.bookByStaffForCustomer(
                    staffUser.getId(), customerId, bookingForm);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã tạo lịch khám qua điện thoại thành công! Mã lịch: " + created.getCode()
                            + " (Trạng thái: Đã xác nhận - CONFIRMED).");
            return "redirect:/doctor/appointments/" + created.getId();
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populatePhoneBookingModel(model, doctor, null, customerId, vetServices, bookingForm, new PetRequest());
            return "doctor/phone-booking";
        }
    }

    private void populatePhoneBookingModel(
            Model model,
            DoctorProfile doctor,
            String keyword,
            Long customerId,
            List<ServiceItem> vetServices,
            BookingRequest bookingForm,
            PetRequest quickPetForm) {

        List<User> matchingCustomers = userRepository
                .searchUsers(RoleName.ROLE_CUSTOMER, keyword, PageRequest.of(0, 15))
                .getContent();

        User selectedCustomer = null;
        List<Pet> customerPets = List.of();
        if (customerId != null) {
            selectedCustomer = userRepository.findById(customerId).orElse(null);
            if (selectedCustomer != null) {
                customerPets = petService.findMyPets(selectedCustomer.getId());
                if (bookingForm.getPetId() == null && !customerPets.isEmpty()) {
                    bookingForm.setPetId(customerPets.get(0).getId());
                }
            }
        }

        List<TimeSlotView> slots = List.of();
        if (bookingForm.getServiceId() != null && bookingForm.getBookingDate() != null) {
            slots = availabilityService.getSlotsForDate(
                    bookingForm.getServiceId(), doctor.getId(), bookingForm.getBookingDate());
            if (bookingForm.getStartTime() == null) {
                slots.stream()
                        .filter(TimeSlotView::available)
                        .findFirst()
                        .ifPresent(first -> bookingForm.setStartTime(first.startTime()));
            }
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("keyword", keyword);
        model.addAttribute("matchingCustomers", matchingCustomers);
        model.addAttribute("selectedCustomer", selectedCustomer);
        model.addAttribute("customerPets", customerPets);
        model.addAttribute("vetServices", vetServices);
        model.addAttribute("slots", slots);
        model.addAttribute("bookingForm", bookingForm);
        model.addAttribute("quickPetForm", quickPetForm);
        model.addAttribute("speciesList", Species.values());
        model.addAttribute("petGenders", PetGender.values());
        model.addAttribute("minDate", LocalDate.now(clock));
        model.addAttribute("maxDate", LocalDate.now(clock).plusDays(30));
    }

    private DoctorProfile requireCurrentDoctor() {
        User user = currentUser.requireUser();
        return doctorProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
    }
}

