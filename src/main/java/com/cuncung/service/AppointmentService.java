package com.cuncung.service;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.DoctorSchedule;
import com.cuncung.entity.DoctorTimeOff;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.ServiceResource;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BookingConflictException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.DoctorScheduleRepository;
import com.cuncung.repository.DoctorTimeOffRepository;
import com.cuncung.repository.PetRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.ServiceResourceRepository;
import com.cuncung.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ trung tâm xử lý Đặt lịch hẹn Đến shop (Khám bệnh VET_EXAM & Dịch vụ GROOMING).
 * Áp dụng Khóa bi quan (PESSIMISTIC_WRITE) theo thứ tự cố định:
 *   (DoctorProfile hoặc ServiceResource) -> Pet
 * để chặn tuyệt đối lỗi đặt trùng lịch đồng thời (Double Booking) mà không gây Deadlock.
 */
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final List<AppointmentStatus> ACTIVE_STATUSES =
            AvailabilityService.ACTIVE_APPOINTMENT_STATUSES;

    private final AppointmentRepository appointmentRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final DoctorTimeOffRepository doctorTimeOffRepository;
    private final ServiceResourceRepository serviceResourceRepository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final CodeGenerator codeGenerator;
    private final Clock clock;

    /**
     * Khách hàng tự đặt lịch hẹn trực tuyến (trạng thái khởi tạo: PENDING).
     */
    @Transactional
    public Appointment bookByCustomer(Long customerId, BookingRequest request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));

        if (!customer.isPhoneVerified()) {
            throw new BusinessException(
                    "Vui lòng xác thực số điện thoại bằng mã OTP trước khi đặt lịch hẹn (BR-ACC-03).");
        }

        return createAppointmentInternal(customer, customer, request, false);
    }

    /**
     * Đặt lịch hẹn cho khách vãng lai (Guest) sau khi đã định danh hồ sơ khách & thú cưng.
     * Lưu trạng thái khởi tạo PENDING và áp dụng đầy đủ khóa bi quan PESSIMISTIC_WRITE chống trùng lịch.
     */
    @Transactional
    public Appointment bookForResolvedCustomer(User customer, BookingRequest request) {
        return createAppointmentInternal(customer, customer, request, false);
    }

    /**
     * Bác sĩ hoặc Admin đặt lịch giúp khách gọi điện thoại (BR-APT-20: lưu thẳng trạng thái CONFIRMED).
     */
    @Transactional
    public Appointment bookByStaffForCustomer(Long staffUserId, Long customerId, BookingRequest request) {
        User staff = userRepository.findById(staffUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân sự tạo lịch."));
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));

        return createAppointmentInternal(customer, staff, request, true);
    }

    private Appointment createAppointmentInternal(
            User customer,
            User createdBy,
            BookingRequest request,
            boolean autoConfirm) {

        ServiceItem service = serviceItemRepository.findById(request.getServiceId())
                .filter(ServiceItem::isActive)
                .orElseThrow(() -> new BusinessException("Dịch vụ không tồn tại hoặc đang tạm ngưng."));

        LocalDate date = request.getBookingDate();
        LocalTime startTime = request.getStartTime().truncatedTo(ChronoUnit.MINUTES);
        validateSlotAlignmentAndHorizon(date, startTime);

        LocalDateTime startAt = LocalDateTime.of(date, startTime);
        LocalDateTime endAt = startAt.plusMinutes(service.getDurationMinutes());

        DoctorProfile lockedDoctor = null;
        ServiceResource lockedResource = null;

        if (service.getServiceType() == ServiceType.VET_EXAM) {
            if (request.getDoctorId() == null) {
                throw new BusinessException("Vui lòng chọn Bác sĩ thú y cho dịch vụ khám bệnh.");
            }
            // Bước 1: Khóa bi quan dòng DoctorProfile trước
            lockedDoctor = doctorProfileRepository.findByIdForUpdate(request.getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ đã chọn."));
        } else {
            if (service.getResource() == null) {
                throw new BusinessException("Dịch vụ Grooming chưa được gắn khu vực phục vụ.");
            }
            // Bước 1: Khóa bi quan dòng ServiceResource (GROOMING_AREA) trước
            lockedResource = serviceResourceRepository.findByIdForUpdate(service.getResource().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu vực Grooming."));
        }

        // Bước 2: Khóa bi quan dòng Pet tiếp theo (thứ tự cố định chống Deadlock)
        Pet lockedPet = petRepository.findByIdForUpdate(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đã chọn."));

        if (!lockedPet.getOwner().getId().equals(customer.getId())) {
            throw new AccessDeniedBusinessException("Thú cưng đã chọn không thuộc quyền sở hữu của khách hàng.");
        }
        if (lockedPet.isDeleted()) {
            throw new BusinessException("Thú cưng đã bị xóa khỏi danh sách hoạt động, không thể đặt lịch hẹn.");
        }

        // Bước 3: Kiểm tra không trùng lịch của chính thú cưng đó
        boolean petBusy = appointmentRepository.existsOverlappingPetAppointment(
                lockedPet.getId(), startAt, endAt, ACTIVE_STATUSES, null);
        if (petBusy) {
            throw new BookingConflictException(
                    "Thú cưng '" + lockedPet.getName() + "' đã có một lịch hẹn khác trùng vào khung giờ này.");
        }

        // Bước 4: Kiểm tra điều kiện chuyên biệt cho Bác sĩ (VET_EXAM) hoặc Khu Grooming (GROOMING)
        if (service.getServiceType() == ServiceType.VET_EXAM) {
            validateDoctorAvailabilityUnderLock(lockedDoctor, date, startTime, endAt.toLocalTime(), startAt, endAt, null);
        } else {
            validateResourceAvailabilityUnderLock(lockedResource, startTime, endAt.toLocalTime(), startAt, endAt, null);
        }

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        Appointment appointment = new Appointment();
        appointment.setCode(codeGenerator.generateAppointmentCode());
        appointment.setCustomer(customer);
        appointment.setPet(lockedPet);
        appointment.setService(service);
        appointment.setDoctor(lockedDoctor);
        appointment.setResource(lockedResource);
        appointment.setStartAt(startAt);
        appointment.setEndAt(endAt);
        appointment.setPrice(service.getPrice());
        appointment.setCustomerNote(
                request.getCustomerNote() != null && !request.getCustomerNote().isBlank()
                        ? request.getCustomerNote().trim()
                        : null);
        appointment.setCreatedBy(createdBy);

        if (autoConfirm) {
            appointment.setStatus(AppointmentStatus.CONFIRMED);
            appointment.setConfirmedAt(now);
        } else {
            appointment.setStatus(AppointmentStatus.PENDING);
        }

        return appointmentRepository.save(appointment);
    }

    private void validateSlotAlignmentAndHorizon(LocalDate date, LocalTime startTime) {
        int minute = startTime.getMinute();
        if (minute != 0 && minute != 30) {
            throw new BusinessException("Giờ bắt đầu lịch hẹn phải là bội số 30 phút (:00 hoặc :30).");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime startAt = LocalDateTime.of(date, startTime);
        if (startAt.isBefore(now.plusMinutes(30))) {
            throw new BusinessException("Lịch hẹn phải cách thời điểm hiện tại ít nhất 30 phút (BR-APT-03).");
        }
        if (date.isAfter(now.toLocalDate().plusDays(30))) {
            throw new BusinessException("Chỉ nhận đặt lịch hẹn tối đa trước 30 ngày (BR-APT-04).");
        }
    }

    public void validateDoctorAvailabilityUnderLock(
            DoctorProfile doctor,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            LocalDateTime startAt,
            LocalDateTime endAt,
            Long excludeAppointmentId) {

        if (!doctor.isAcceptingAppointments() || !doctor.getUser().isEnabled()) {
            throw new BusinessException("Bác sĩ hiện đang tạm ngưng nhận lịch hẹn mới.");
        }

        int dow = date.getDayOfWeek().getValue();
        List<DoctorSchedule> shifts = doctorScheduleRepository
                .findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(doctor.getId(), dow);

        boolean withinShift = shifts.stream()
                .anyMatch(s -> !startTime.isBefore(s.getStartTime()) && !endTime.isAfter(s.getEndTime()));
        if (!withinShift) {
            throw new BusinessException("Khung giờ đã chọn nằm ngoài ca làm việc trong ngày của bác sĩ (BR-APT-06).");
        }

        List<DoctorTimeOff> timeOffs = doctorTimeOffRepository.findOverlappingTimeOffs(
                doctor.getId(), startAt, endAt);
        if (!timeOffs.isEmpty()) {
            throw new BookingConflictException("Bác sĩ có lịch nghỉ trong khung giờ bạn chọn (BR-APT-07).");
        }

        boolean doctorBusy = appointmentRepository.existsOverlappingDoctorAppointment(
                doctor.getId(), startAt, endAt, ACTIVE_STATUSES, excludeAppointmentId);
        if (doctorBusy) {
            throw new BookingConflictException(
                    "Khung giờ này của bác sĩ vừa có khách hàng khác đặt trước. Vui lòng chọn khung giờ khác (BR-APT-08).");
        }
    }

    public void validateResourceAvailabilityUnderLock(
            ServiceResource resource,
            LocalTime startTime,
            LocalTime endTime,
            LocalDateTime startAt,
            LocalDateTime endAt,
            Long excludeAppointmentId) {

        if (!resource.isActive()) {
            throw new BusinessException("Khu vực dịch vụ Spa Grooming hiện đang tạm ngưng.");
        }

        if (startTime.isBefore(resource.getOpenTime()) || endTime.isAfter(resource.getCloseTime())) {
            throw new BusinessException(
                    "Khung giờ dịch vụ vượt ngoài giờ mở cửa khu Spa ("
                            + resource.getOpenTime() + " – " + resource.getCloseTime() + ").");
        }

        long activeCount = appointmentRepository.countOverlappingResourceAppointments(
                resource.getId(), startAt, endAt, ACTIVE_STATUSES, excludeAppointmentId);
        if (activeCount >= resource.getCapacity()) {
            throw new BookingConflictException(
                    "Khu Spa Grooming đã kín đủ " + resource.getCapacity()
                            + " chỗ trong khung giờ này. Vui lòng chọn khung giờ khác (BR-GRM-03).");
        }
    }

    @Transactional
    public void cancelByCustomer(Long appointmentId, Long customerId, String cancelReason) {
        Appointment appointment = appointmentRepository.findWithDetailsById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn."));

        if (!appointment.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền hủy lịch hẹn này.");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Chỉ có thể hủy lịch hẹn đang ở trạng thái Chờ xác nhận hoặc Đã xác nhận.");
        }

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        if (!appointment.getStartAt().isAfter(now)) {
            throw new BusinessException("Không thể tự hủy lịch hẹn đã tới hoặc đã qua giờ bắt đầu.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(now);
        appointment.setCancelReason(
                cancelReason != null && !cancelReason.isBlank()
                        ? cancelReason.trim()
                        : "Khách hàng chủ động hủy lịch");
        appointmentRepository.save(appointment);
    }

    /**
     * Bác sĩ xác nhận lịch khám được phân công cho mình (PENDING -> CONFIRMED).
     */
    @Transactional
    public Appointment confirmByDoctor(Long appointmentId, Long doctorId) {
        Appointment appointment = requireDoctorAppointment(appointmentId, doctorId);
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("Chỉ có thể xác nhận lịch hẹn đang ở trạng thái Chờ xác nhận (PENDING).");
        }
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setConfirmedAt(now);
        return appointmentRepository.save(appointment);
    }

    /**
     * Bác sĩ đánh dấu khách vắng mặt (CONFIRMED -> NO_SHOW).
     */
    @Transactional
    public Appointment markNoShowByDoctor(Long appointmentId, Long doctorId) {
        Appointment appointment = requireDoctorAppointment(appointmentId, doctorId);
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Chỉ có thể đánh dấu Vắng mặt cho lịch hẹn Đã xác nhận (CONFIRMED).");
        }
        appointment.setStatus(AppointmentStatus.NO_SHOW);
        return appointmentRepository.save(appointment);
    }

    /**
     * Bác sĩ hủy lịch khám được phân công cho mình (PENDING/CONFIRMED -> CANCELLED).
     */
    @Transactional
    public Appointment cancelByDoctor(Long appointmentId, Long doctorId, String cancelReason) {
        Appointment appointment = requireDoctorAppointment(appointmentId, doctorId);
        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Chỉ có thể hủy lịch hẹn đang ở trạng thái Chờ xác nhận hoặc Đã xác nhận.");
        }
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(now);
        appointment.setCancelReason(
                cancelReason != null && !cancelReason.isBlank()
                        ? cancelReason.trim()
                        : "Bác sĩ hủy lịch hẹn");
        return appointmentRepository.save(appointment);
    }

    public Appointment requireDoctorAppointment(Long appointmentId, Long doctorId) {
        Appointment appointment = appointmentRepository.findWithDetailsById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + appointmentId));
        if (appointment.getDoctor() == null || !appointment.getDoctor().getId().equals(doctorId)) {
            throw new AccessDeniedBusinessException("Lịch hẹn này không thuộc phân công của bạn.");
        }
        return appointment;
    }

    /**
     * Trả về danh sách trạng thái kế tiếp hợp lệ mà Admin có thể chuyển cho lịch hẹn (Phase 5 FE-BE sync).
     */
    public List<AppointmentStatus> getAllowedNextStatusesForAdmin(Appointment appointment) {
        if (appointment == null || appointment.getStatus() == null) {
            return List.of();
        }
        return switch (appointment.getStatus()) {
            case PENDING -> List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED);
            case CONFIRMED -> {
                boolean canComplete = appointment.getService() != null
                        && (appointment.getService().getServiceType() == ServiceType.GROOMING
                        || appointment.getMedicalRecord() != null);
                yield canComplete
                        ? List.of(AppointmentStatus.COMPLETED, AppointmentStatus.NO_SHOW, AppointmentStatus.CANCELLED)
                        : List.of(AppointmentStatus.NO_SHOW, AppointmentStatus.CANCELLED);
            }
            case COMPLETED, CANCELLED, NO_SHOW -> List.of();
        };
    }

    /**
     * Admin cập nhật trạng thái lịch hẹn theo vòng đời hợp lệ (State Machine):
     * - Trạng thái kết thúc (COMPLETED, CANCELLED, NO_SHOW) không được chuyển ngược để tránh Double Booking.
     * - PENDING -> CONFIRMED hoặc CANCELLED.
     * - CONFIRMED -> COMPLETED (VET_EXAM yêu cầu đã có hồ sơ khám), NO_SHOW hoặc CANCELLED.
     */
    @Transactional
    public Appointment updateStatusByAdmin(Long appointmentId, AppointmentStatus targetStatus, String cancelReason) {
        Appointment appointment = appointmentRepository.findWithDetailsById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + appointmentId));

        AppointmentStatus currentStatus = appointment.getStatus();
        if (currentStatus == targetStatus) {
            throw new BusinessException("Lịch hẹn đã ở trạng thái '" + targetStatus.getDisplayName() + "'.");
        }

        if (currentStatus == AppointmentStatus.COMPLETED
                || currentStatus == AppointmentStatus.CANCELLED
                || currentStatus == AppointmentStatus.NO_SHOW) {
            throw new BusinessException(
                    "Không thể thay đổi trạng thái của lịch hẹn đã kết thúc (" + currentStatus.getDisplayName() + ").");
        }

        if (currentStatus == AppointmentStatus.PENDING
                && targetStatus != AppointmentStatus.CONFIRMED
                && targetStatus != AppointmentStatus.CANCELLED) {
            throw new BusinessException(
                    "Lịch hẹn đang Chờ xác nhận chỉ có thể chuyển sang Đã xác nhận hoặc Hủy.");
        }

        if (currentStatus == AppointmentStatus.CONFIRMED
                && targetStatus == AppointmentStatus.PENDING) {
            throw new BusinessException("Không thể chuyển ngược lịch Đã xác nhận về Chờ xác nhận.");
        }

        if (targetStatus == AppointmentStatus.COMPLETED
                && appointment.getService().getServiceType() == ServiceType.VET_EXAM
                && appointment.getMedicalRecord() == null) {
            throw new BusinessException(
                    "Lịch khám thú y cần được Bác sĩ lập Hồ sơ khám bệnh trước khi chuyển sang Hoàn thành.");
        }

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        if (targetStatus == AppointmentStatus.CONFIRMED) {
            appointment.setStatus(AppointmentStatus.CONFIRMED);
            appointment.setConfirmedAt(now);
        } else if (targetStatus == AppointmentStatus.COMPLETED) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointment.setCompletedAt(now);
        } else if (targetStatus == AppointmentStatus.NO_SHOW) {
            appointment.setStatus(AppointmentStatus.NO_SHOW);
        } else if (targetStatus == AppointmentStatus.CANCELLED) {
            appointment.setStatus(AppointmentStatus.CANCELLED);
            appointment.setCancelledAt(now);
            appointment.setCancelReason(
                    cancelReason != null && !cancelReason.isBlank()
                            ? cancelReason.trim()
                            : "Quản trị viên hủy lịch hẹn");
        }
        return appointmentRepository.save(appointment);
    }
}

