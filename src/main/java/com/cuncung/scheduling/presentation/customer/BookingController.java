package com.cuncung.scheduling.presentation.customer;

import com.cuncung.clinical.domain.MedicalRecord;
import com.cuncung.clinical.infrastructure.persistence.MedicalRecordRepository;
import com.cuncung.customer.application.PetService;
import com.cuncung.customer.domain.Pet;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.security.CurrentUser;
import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.platform.infrastructure.config.AppProperties;
import com.cuncung.scheduling.application.AppointmentQueryService;
import com.cuncung.scheduling.application.AppointmentQueryService.CustomerAppointmentCounts;
import com.cuncung.scheduling.application.AppointmentService;
import com.cuncung.scheduling.application.AvailabilityService;
import com.cuncung.scheduling.application.dto.request.BookingRequest;
import com.cuncung.scheduling.application.dto.response.TimeSlotView;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceItemRepository;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
  private final AppointmentQueryService appointmentQueryService;
  private final AppointmentRepository appointmentRepository;
  private final MedicalRecordRepository medicalRecordRepository;
  private final AppProperties appProperties;
  private final Clock clock;

  public record BranchOption(String code, String name, String address) {}

  public record PaymentMethodOption(
      String code, String name, String description, String icon, boolean enabled) {}

  private List<BranchOption> getActiveBranches() {
    AppProperties.Store store = appProperties.getStore();
    return List.of(
        new BranchOption(store.getBranchCode(), store.getBranchName(), store.getBranchAddress()));
  }

  private List<PaymentMethodOption> getActivePaymentMethods() {
    return List.of(
        new PaymentMethodOption(
            "CASH",
            "Tiền mặt",
            "Thanh toán trực tiếp tại cơ sở khi sử dụng dịch vụ.",
            "bi-cash-stack",
            true));
  }

  @GetMapping("/booking")
  public String bookingPage(
      @RequestParam(required = false) Long serviceId,
      @RequestParam(required = false) Long doctorId,
      @RequestParam(required = false) Long petId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate bookingDate,
      Model model) {

    return populateBookingModel(serviceId, doctorId, petId, bookingDate, model);
  }

  @PostMapping("/booking")
  public String submitBooking(
      @Valid @ModelAttribute("bookingRequest") BookingRequest bookingRequest,
      BindingResult bindingResult,
      @RequestParam(name = "extraPetNames", required = false) String extraPetNames,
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

    if (extraPetNames != null && !extraPetNames.isBlank()) {
      String prefix = "[Thú cưng đi cùng: " + extraPetNames.trim() + "]";
      String existingNote =
          bookingRequest.getCustomerNote() != null ? bookingRequest.getCustomerNote().trim() : "";
      String combined = existingNote.isEmpty() ? prefix : prefix + " " + existingNote;
      bookingRequest.setCustomerNote(
          combined.length() > 500 ? combined.substring(0, 500) : combined);
    }

    try {
      Appointment saved =
          appointmentService.bookByCustomer(currentUser.requireUserId(), bookingRequest);
      return "redirect:/customer/booking-success/" + saved.getId();
    } catch (AccessDeniedBusinessException ex) {
      throw ex;
    } catch (BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
      redirectAttributes.addFlashAttribute("bookingRequest", bookingRequest);
      return "redirect:/customer/booking?serviceId="
          + (bookingRequest.getServiceId() != null ? bookingRequest.getServiceId() : "")
          + "&doctorId="
          + (bookingRequest.getDoctorId() != null ? bookingRequest.getDoctorId() : "")
          + "&petId="
          + (bookingRequest.getPetId() != null ? bookingRequest.getPetId() : "")
          + "&bookingDate="
          + (bookingRequest.getBookingDate() != null ? bookingRequest.getBookingDate() : "");
    }
  }

  @GetMapping("/booking-success/{bookingId}")
  public String bookingSuccess(@PathVariable Long bookingId, Model model) {
    Long userId = currentUser.requireUserId();
    Appointment appointment =
        appointmentRepository
            .findWithDetailsById(bookingId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + bookingId));
    if (!appointment.getCustomer().getId().equals(userId)) {
      throw new AccessDeniedBusinessException(
          "Bạn không có quyền xem xác nhận lịch hẹn của tài khoản khác.");
    }

    List<BranchOption> branches = getActiveBranches();
    List<PaymentMethodOption> paymentMethods = getActivePaymentMethods();

    model.addAttribute("hideSidebar", true);
    model.addAttribute("appointment", appointment);
    model.addAttribute("branch", branches.getFirst());
    model.addAttribute("paymentMethod", paymentMethods.getFirst());
    return "customer/booking-success";
  }

  private String populateBookingModel(
      Long serviceId, Long doctorId, Long petId, LocalDate bookingDate, Model model) {

    User user = currentUser.requireUser();
    List<Pet> myPets = petService.findMyPets(user.getId());
    List<ServiceItem> allServices =
        serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc();
    List<ServiceItem> groomingServices =
        allServices.stream().filter(s -> s.getServiceType() == ServiceType.GROOMING).toList();
    List<ServiceItem> vetServices =
        allServices.stream().filter(s -> s.getServiceType() == ServiceType.VET_EXAM).toList();
    List<DoctorProfile> doctors =
        doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc();
    List<String> specialties =
        doctors.stream()
            .map(DoctorProfile::getSpecialization)
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new))
            .stream()
            .toList();

    LocalDate today = LocalDate.now(clock);
    LocalDate selectedDate = bookingDate;

    ServiceItem selectedService = null;
    if (serviceId != null) {
      selectedService =
          allServices.stream().filter(s -> s.getId().equals(serviceId)).findFirst().orElse(null);
    }

    Long selectedServiceId = selectedService != null ? selectedService.getId() : null;
    boolean isMedicalTab =
        (selectedService != null && selectedService.getServiceType() == ServiceType.VET_EXAM)
            || (selectedService == null && doctorId != null);
    String activeTab = isMedicalTab ? "MEDICAL" : "SERVICE";

    Long selectedDoctorId = isMedicalTab ? doctorId : null;
    final Long effectiveDoctorId = selectedDoctorId;
    DoctorProfile selectedDoctor =
        effectiveDoctorId != null
            ? doctors.stream()
                .filter(d -> d.getId().equals(effectiveDoctorId))
                .findFirst()
                .orElse(null)
            : null;

    String selectedSpecialty = selectedDoctor != null ? selectedDoctor.getSpecialization() : "";

    boolean canLoadSlots =
        selectedServiceId != null
            && selectedDate != null
            && (!isMedicalTab || effectiveDoctorId != null);
    List<TimeSlotView> slots =
        canLoadSlots
            ? availabilityService.getSlotsForDate(
                selectedServiceId, effectiveDoctorId, selectedDate)
            : List.of();

    if (!model.containsAttribute("bookingRequest")) {
      BookingRequest form = new BookingRequest();
      form.setPetId(petId);
      form.setServiceId(selectedServiceId);
      form.setDoctorId(effectiveDoctorId);
      form.setBookingDate(selectedDate);
      model.addAttribute("bookingRequest", form);
    }

    long availableSlotCount = slots.stream().filter(TimeSlotView::available).count();

    BookingRequest activeForm = (BookingRequest) model.getAttribute("bookingRequest");
    Pet selectedPet =
        myPets.stream()
            .filter(
                p ->
                    activeForm != null
                        && activeForm.getPetId() != null
                        && p.getId().equals(activeForm.getPetId()))
            .findFirst()
            .orElse(null);

    List<BranchOption> branches = getActiveBranches();
    List<PaymentMethodOption> paymentMethods = getActivePaymentMethods();

    model.addAttribute("hideSidebar", true);
    model.addAttribute("user", user);
    model.addAttribute("branches", branches);
    model.addAttribute("defaultBranch", branches.getFirst());
    model.addAttribute("paymentMethods", paymentMethods);
    model.addAttribute("defaultPaymentMethod", paymentMethods.getFirst());
    model.addAttribute("minBookingDate", today);
    model.addAttribute("maxBookingDate", today.plusDays(30));
    model.addAttribute("pets", myPets);
    model.addAttribute("selectedPet", selectedPet);
    model.addAttribute("services", allServices);
    model.addAttribute("groomingServices", groomingServices);
    model.addAttribute("vetServices", vetServices);
    model.addAttribute("doctors", doctors);
    model.addAttribute("specialties", specialties);
    model.addAttribute("selectedSpecialty", selectedSpecialty);
    model.addAttribute("activeTab", activeTab);
    model.addAttribute("selectedService", selectedService);
    model.addAttribute("selectedDoctor", selectedDoctor);
    model.addAttribute("slots", slots);
    model.addAttribute("availableSlotCount", availableSlotCount);
    return "customer/booking";
  }

  @GetMapping("/appointments")
  public String myAppointments(
      @RequestParam(required = false) String filter,
      @RequestParam(required = false) String keyword,
      @RequestParam(defaultValue = "startAt") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      Model model) {
    Long userId = currentUser.requireUserId();
    String normalizedFilter =
        filter != null && !filter.isBlank() ? filter.trim().toLowerCase() : "all";

    CustomerAppointmentCounts counts = appointmentQueryService.getCustomerCounts(userId);
    Page<Appointment> appointmentPage =
        appointmentQueryService.searchCustomerAppointments(
            userId, normalizedFilter, keyword, sortBy, sortDir, page, size);

    model.addAttribute("appointmentPage", appointmentPage);
    model.addAttribute("appointments", appointmentPage.getContent());
    model.addAttribute("selectedFilter", normalizedFilter);
    model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
    model.addAttribute("sortBy", sortBy);
    model.addAttribute("sortDir", sortDir);
    model.addAttribute("totalCount", counts.total());
    model.addAttribute("upcomingCount", counts.upcoming());
    model.addAttribute("completedCount", counts.completed());
    model.addAttribute("cancelledCount", counts.cancelled());
    return "customer/appointments";
  }

  @GetMapping("/appointments/{id}")
  public String appointmentDetail(@PathVariable Long id, Model model) {
    Long userId = currentUser.requireUserId();
    Appointment appointment =
        appointmentRepository
            .findWithDetailsById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + id));
    if (!appointment.getCustomer().getId().equals(userId)) {
      throw new AccessDeniedBusinessException(
          "Bạn không có quyền xem lịch hẹn của tài khoản khác.");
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

  @PostMapping("/appointments/{id}/reschedule")
  public String reschedule(
      @PathVariable Long id,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
      @RequestParam @DateTimeFormat(pattern = "HH:mm") java.time.LocalTime startTime,
      @RequestParam(required = false) Long doctorId,
      RedirectAttributes flash) {
    BookingRequest request = new BookingRequest();
    request.setBookingDate(bookingDate);
    request.setStartTime(startTime);
    request.setDoctorId(doctorId);
    try {
      Appointment replacement =
          appointmentService.rescheduleByCustomer(id, currentUser.requireUserId(), request);
      flash.addFlashAttribute("successMessage", "Đã đổi lịch hẹn.");
      return "redirect:/customer/appointments/" + replacement.getId();
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/customer/appointments/" + id;
  }

  @GetMapping("/medical-records")
  public String myMedicalRecords(Model model) {
    Long userId = currentUser.requireUserId();
    model.addAttribute(
        "records",
        medicalRecordRepository.findByAppointment_Customer_IdOrderByCreatedAtDesc(userId).stream()
            .filter(MedicalRecord::isFinalized)
            .toList());
    return "customer/medical-records";
  }

  @GetMapping("/medical-records/{id}")
  public String medicalRecordDetail(@PathVariable Long id, Model model) {
    Long userId = currentUser.requireUserId();
    MedicalRecord record =
        medicalRecordRepository
            .findWithDetailsById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy hồ sơ khám bệnh #" + id));
    if (!record.getAppointment().getCustomer().getId().equals(userId)) {
      throw new AccessDeniedBusinessException(
          "Bạn không có quyền xem hồ sơ khám bệnh của khách hàng khác.");
    }
    if (!record.isFinalized())
      throw new ResourceNotFoundException("Bệnh án đang được bác sĩ hoàn thiện.");
    model.addAttribute("record", record);
    return "customer/medical-record-detail";
  }
}
