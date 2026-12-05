package com.cuncung.controller.api;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.response.AppointmentSummaryResponse;
import com.cuncung.dto.response.DoctorSummaryResponse;
import com.cuncung.dto.response.ServiceSummaryResponse;
import com.cuncung.dto.response.SlotAvailabilityResponse;
import com.cuncung.dto.response.SlotAvailabilityResponse.SlotItem;
import com.cuncung.dto.response.TimeSlotView;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.AppointmentService;
import com.cuncung.service.AvailabilityService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * RESTful API cho luồng Đặt lịch khám thú y & Spa Grooming (/api/v1/**):
 * - GET  /api/v1/services
 * - GET  /api/v1/doctors
 * - GET  /api/v1/availability/slots
 * - POST /api/v1/appointments (tái sử dụng AppointmentService với khóa bi quan PESSIMISTIC_WRITE)
 * - PATCH /api/v1/appointments/{id}/cancel
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BookingApiController {

    private final ServiceItemRepository serviceItemRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final AvailabilityService availabilityService;
    private final AppointmentService appointmentService;
    private final CurrentUser currentUser;

    @GetMapping("/services")
    public List<ServiceSummaryResponse> listServices(
            @RequestParam(name = "type", required = false) ServiceType serviceType) {
        List<ServiceItem> services = serviceType != null
                ? serviceItemRepository.findByServiceTypeAndActiveTrueOrderByPriceAsc(serviceType)
                : serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc();
        return services.stream().map(ServiceSummaryResponse::from).toList();
    }

    @GetMapping("/doctors")
    public List<DoctorSummaryResponse> listDoctors() {
        return doctorProfileRepository.findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc()
                .stream()
                .map(DoctorSummaryResponse::from)
                .toList();
    }

    @GetMapping("/availability/slots")
    public SlotAvailabilityResponse getAvailableSlots(
            @RequestParam("serviceId") Long serviceId,
            @RequestParam(name = "doctorId", required = false) Long doctorId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        ServiceItem service = serviceItemRepository.findWithResourceById(serviceId)
                .filter(ServiceItem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ #" + serviceId));

        DoctorProfile selectedDoctor = null;
        Long effectiveDoctorId = doctorId;
        if (service.getServiceType() == ServiceType.VET_EXAM) {
            if (effectiveDoctorId == null) {
                List<DoctorProfile> activeDoctors = doctorProfileRepository
                        .findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc();
                if (!activeDoctors.isEmpty()) {
                    selectedDoctor = activeDoctors.getFirst();
                    effectiveDoctorId = selectedDoctor.getId();
                }
            } else {
                selectedDoctor = doctorProfileRepository.findWithUserById(effectiveDoctorId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ #" + doctorId));
            }
        }

        List<TimeSlotView> rawSlots = availabilityService.getSlotsForDate(serviceId, effectiveDoctorId, date);
        List<SlotItem> slotItems = rawSlots.stream().map(SlotItem::from).toList();
        long availableCount = slotItems.stream().filter(SlotItem::available).count();

        return new SlotAvailabilityResponse(
                ServiceSummaryResponse.from(service),
                selectedDoctor != null ? DoctorSummaryResponse.from(selectedDoctor) : null,
                date,
                availableCount,
                slotItems);
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentSummaryResponse> createAppointment(
            @Valid @RequestBody BookingRequest request) {
        Long customerId = currentUser.requireUserId();
        Appointment created = appointmentService.bookByCustomer(customerId, request);
        Appointment detailed = appointmentRepository.findWithDetailsById(created.getId()).orElse(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(AppointmentSummaryResponse.from(detailed));
    }

    @PatchMapping("/appointments/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(name = "cancelReason", required = false) String cancelReasonParam,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = cancelReasonParam;
        if ((reason == null || reason.isBlank()) && body != null) {
            reason = body.get("cancelReason");
        }
        appointmentService.cancelByCustomer(id, currentUser.requireUserId(), reason);
        return ResponseEntity.ok(Map.of(
                "id", id,
                "status", "CANCELLED",
                "message", "Đã hủy lịch hẹn thành công. Khung giờ đã được mở trống lại."));
    }
}
