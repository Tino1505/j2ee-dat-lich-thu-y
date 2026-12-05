package com.cuncung.controller.publicsite;

import com.cuncung.config.AppProperties;
import com.cuncung.controller.customer.BookingController.BranchOption;
import com.cuncung.controller.customer.BookingController.PaymentMethodOption;
import com.cuncung.dto.request.GuestBookingRequest;
import com.cuncung.dto.response.TimeSlotView;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.service.AvailabilityService;
import com.cuncung.service.GuestBookingService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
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
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Controller công khai cho phép Khách chưa đăng nhập (Guest) đặt lịch Khám bệnh & Spa trực tiếp (/booking).
 * - Nếu khách đã đăng nhập với ROLE_CUSTOMER -> tự động chuyển mượt sang /customer/booking (tự điền thông tin tài khoản).
 * - Nếu là Guest -> hiển thị form đặt lịch đầy đủ và xác nhận an toàn qua /booking/success/{id}?code=APT-...
 */
@Controller
@RequestMapping("/booking")
@RequiredArgsConstructor
public class PublicBookingController {

    private static final String SESSION_GUEST_BOOKING_IDS = "GUEST_BOOKING_IDS";

    private final ServiceItemRepository serviceItemRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final AvailabilityService availabilityService;
    private final GuestBookingService guestBookingService;
    private final AppProperties appProperties;
    private final Clock clock;

    private List<BranchOption> getActiveBranches() {
        AppProperties.Store store = appProperties.getStore();
        return List.of(new BranchOption(
                store.getBranchCode(),
                store.getBranchName(),
                store.getBranchAddress()));
    }

    private List<PaymentMethodOption> getActivePaymentMethods() {
        return List.of(new PaymentMethodOption(
                "CASH",
                "Tiền mặt",
                "Thanh toán trực tiếp tại cơ sở khi sử dụng dịch vụ.",
                "bi-cash-stack",
                true));
    }

    private boolean isLoggedInCustomer(Authentication auth) {
        return auth != null
                && auth.isAuthenticated()
                && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CUSTOMER".equals(a.getAuthority()));
    }

    @GetMapping
    public String publicBookingPage(
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
            Authentication authentication,
            Model model) {

        // Nếu đã đăng nhập tài khoản Khách hàng -> chuyển sang /customer/booking để tự động lấy thông tin tài khoản & thú cưng
        if (isLoggedInCustomer(authentication)) {
            UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/customer/booking");
            if (serviceId != null) builder.queryParam("serviceId", serviceId);
            if (doctorId != null) builder.queryParam("doctorId", doctorId);
            if (bookingDate != null) builder.queryParam("bookingDate", bookingDate);
            return "redirect:" + builder.toUriString();
        }

        return populateGuestBookingModel(serviceId, doctorId, bookingDate, model);
    }

    @PostMapping
    public String submitGuestBooking(
            @Valid @ModelAttribute("guestBookingRequest") GuestBookingRequest guestRequest,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Vui lòng kiểm tra lại các trường thông tin đặt lịch: "
                            + bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return populateGuestBookingModel(
                    guestRequest.getServiceId(),
                    guestRequest.getDoctorId(),
                    guestRequest.getBookingDate(),
                    model);
        }

        try {
            Appointment saved = guestBookingService.bookByGuest(guestRequest);
            rememberGuestBookingInSession(session, saved.getId());
            return "redirect:/booking/success/" + saved.getId() + "?code=" + saved.getCode();
        } catch (AccessDeniedBusinessException ex) {
            throw ex;
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("guestBookingRequest", guestRequest);
            UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/booking");
            if (guestRequest.getServiceId() != null) builder.queryParam("serviceId", guestRequest.getServiceId());
            if (guestRequest.getDoctorId() != null) builder.queryParam("doctorId", guestRequest.getDoctorId());
            if (guestRequest.getBookingDate() != null) builder.queryParam("bookingDate", guestRequest.getBookingDate());
            return "redirect:" + builder.toUriString();
        }
    }

    @GetMapping("/success/{bookingId}")
    public String guestBookingSuccess(
            @PathVariable Long bookingId,
            @RequestParam(name = "code", required = false) String code,
            HttpSession session,
            Model model) {

        Appointment appointment = appointmentRepository.findWithDetailsById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + bookingId));

        boolean codeMatches = code != null && !code.isBlank() && appointment.getCode().equalsIgnoreCase(code.trim());
        boolean inSession = isGuestBookingInSession(session, bookingId);
        if (!codeMatches && !inSession) {
            throw new AccessDeniedBusinessException("Mã xác nhận lịch hẹn không hợp lệ hoặc bạn không có quyền xem lịch hẹn này.");
        }

        model.addAttribute("appointment", appointment);
        model.addAttribute("branch", getActiveBranches().getFirst());
        model.addAttribute("paymentMethod", getActivePaymentMethods().getFirst());
        return "public/booking-success";
    }

    @SuppressWarnings("unchecked")
    private void rememberGuestBookingInSession(HttpSession session, Long bookingId) {
        if (session == null || bookingId == null) return;
        Set<Long> ids = (Set<Long>) session.getAttribute(SESSION_GUEST_BOOKING_IDS);
        if (ids == null) {
            ids = new HashSet<>();
        }
        ids.add(bookingId);
        session.setAttribute(SESSION_GUEST_BOOKING_IDS, ids);
    }

    @SuppressWarnings("unchecked")
    private boolean isGuestBookingInSession(HttpSession session, Long bookingId) {
        if (session == null || bookingId == null) return false;
        Set<Long> ids = (Set<Long>) session.getAttribute(SESSION_GUEST_BOOKING_IDS);
        return ids != null && ids.contains(bookingId);
    }

    private String populateGuestBookingModel(
            Long serviceId,
            Long doctorId,
            LocalDate bookingDate,
            Model model) {

        List<ServiceItem> allServices = serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc();
        List<ServiceItem> groomingServices = allServices.stream()
                .filter(s -> s.getServiceType() == ServiceType.GROOMING)
                .toList();
        List<ServiceItem> vetServices = allServices.stream()
                .filter(s -> s.getServiceType() == ServiceType.VET_EXAM)
                .toList();
        List<DoctorProfile> doctors = doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc();
        List<String> specialties = doctors.stream()
                .map(DoctorProfile::getSpecialization)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .toList();

        LocalDate today = LocalDate.now(clock);
        ServiceItem selectedService = serviceId != null
                ? allServices.stream().filter(s -> s.getId().equals(serviceId)).findFirst().orElse(null)
                : null;

        Long selectedServiceId = selectedService != null ? selectedService.getId() : null;
        boolean isMedicalTab = (selectedService != null && selectedService.getServiceType() == ServiceType.VET_EXAM)
                || (selectedService == null && doctorId != null);
        String activeTab = isMedicalTab ? "MEDICAL" : "SERVICE";

        Long effectiveDoctorId = isMedicalTab ? doctorId : null;
        DoctorProfile selectedDoctor = effectiveDoctorId != null
                ? doctors.stream().filter(d -> d.getId().equals(effectiveDoctorId)).findFirst().orElse(null)
                : null;
        String selectedSpecialty = selectedDoctor != null ? selectedDoctor.getSpecialization() : "";

        boolean canLoadSlots = selectedServiceId != null
                && bookingDate != null
                && (!isMedicalTab || effectiveDoctorId != null);
        List<TimeSlotView> slots = canLoadSlots
                ? availabilityService.getSlotsForDate(selectedServiceId, effectiveDoctorId, bookingDate)
                : List.of();

        if (!model.containsAttribute("guestBookingRequest")) {
            GuestBookingRequest form = new GuestBookingRequest();
            form.setServiceId(selectedServiceId);
            form.setDoctorId(effectiveDoctorId);
            form.setBookingDate(bookingDate);
            model.addAttribute("guestBookingRequest", form);
        }

        long availableSlotCount = slots.stream().filter(TimeSlotView::available).count();
        List<BranchOption> branches = getActiveBranches();
        List<PaymentMethodOption> paymentMethods = getActivePaymentMethods();

        model.addAttribute("branches", branches);
        model.addAttribute("defaultBranch", branches.getFirst());
        model.addAttribute("paymentMethods", paymentMethods);
        model.addAttribute("defaultPaymentMethod", paymentMethods.getFirst());
        model.addAttribute("minBookingDate", today);
        model.addAttribute("maxBookingDate", today.plusDays(30));
        model.addAttribute("groomingServices", groomingServices);
        model.addAttribute("vetServices", vetServices);
        model.addAttribute("doctors", doctors);
        model.addAttribute("specialties", specialties);
        model.addAttribute("selectedSpecialty", selectedSpecialty);
        model.addAttribute("activeTab", activeTab);
        model.addAttribute("selectedService", selectedService);
        model.addAttribute("selectedDoctor", selectedDoctor);
        model.addAttribute("speciesList", Species.values());
        model.addAttribute("slots", slots);
        model.addAttribute("availableSlotCount", availableSlotCount);
        return "public/booking";
    }
}
