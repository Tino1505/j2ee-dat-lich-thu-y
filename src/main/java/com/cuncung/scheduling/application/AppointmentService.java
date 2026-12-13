package com.cuncung.scheduling.application;

import com.cuncung.customer.domain.Pet;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.application.CodeGenerator;
import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BookingConflictException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.application.dto.request.BookingRequest;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.domain.DoctorSchedule;
import com.cuncung.scheduling.domain.DoctorTimeOff;
import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceResource;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorScheduleRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorTimeOffRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceItemRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceResourceRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentService {
  @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;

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
  private final ResourceCapacityPolicy capacityPolicy;
  private final AuditService auditService;

  @Transactional
  public Appointment bookByCustomer(Long customerId, BookingRequest request) {
    User customer =
        userRepository
            .findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));

    if (!customer.isPhoneVerified()) {
      throw new BusinessException(
          "Vui lòng xác nhận số điện thoại tại quầy trước khi đặt lịch hẹn.");
    }

    return createAppointmentInternal(customer, customer, request, false);
  }

  @Transactional
  public Appointment bookForResolvedCustomer(User customer, BookingRequest request) {
    return createAppointmentInternal(customer, customer, request, false);
  }

  @Transactional
  public Appointment bookByStaffForCustomer(
      Long staffUserId, Long customerId, BookingRequest request) {
    User staff =
        userRepository
            .findById(staffUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân sự tạo lịch."));
    User customer =
        userRepository
            .findById(customerId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));

    if (staff.getRole().getName() != com.cuncung.identity.domain.RoleName.ROLE_ADMIN
        && staff.getRole().getName() != com.cuncung.identity.domain.RoleName.ROLE_DOCTOR)
      throw new AccessDeniedBusinessException("Tài khoản không có quyền đặt lịch thay khách.");
    if (staff.getRole().getName() == com.cuncung.identity.domain.RoleName.ROLE_DOCTOR
        && request.getDoctorId() != null
        && !doctorProfileRepository
            .findById(request.getDoctorId())
            .orElseThrow()
            .getUser()
            .getId()
            .equals(staffUserId))
      throw new AccessDeniedBusinessException("Chỉ đặt lịch cho bác sĩ đang thực hiện thao tác.");
    return createAppointmentInternal(customer, staff, request, true);
  }

  private Appointment createAppointmentInternal(
      User customer, User createdBy, BookingRequest request, boolean autoConfirm) {

    if (!customer.isEnabled()
        || customer.getRole().getName() != com.cuncung.identity.domain.RoleName.ROLE_CUSTOMER)
      throw new BusinessException("Tài khoản khách hàng không hoạt động.");
    ServiceItem service =
        serviceItemRepository
            .findById(request.getServiceId())
            .filter(ServiceItem::isActive)
            .orElseThrow(() -> new BusinessException("Dịch vụ không tồn tại hoặc đang tạm ngưng."));

    LocalDate date = request.getBookingDate();
    LocalTime startTime = request.getStartTime().truncatedTo(ChronoUnit.MINUTES);
    validateSlotAlignmentAndHorizon(date, startTime);

    LocalDateTime startAt = LocalDateTime.of(date, startTime);
    LocalDateTime endAt = startAt.plusMinutes(service.getDurationMinutes());
    if (!endAt.toLocalDate().equals(date))
      throw new BusinessException("Dịch vụ phải kết thúc trong ngày đặt lịch.");

    DoctorProfile lockedDoctor = null;
    ServiceResource lockedResource = null;

    if (service.getServiceType() == ServiceType.VET_EXAM) {
      if (request.getDoctorId() == null) {
        throw new BusinessException("Vui lòng chọn Bác sĩ thú y cho dịch vụ khám bệnh.");
      }

      lockedDoctor =
          doctorProfileRepository
              .findByIdForUpdate(request.getDoctorId())
              .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ đã chọn."));
    } else {
      if (service.getResource() == null) {
        throw new BusinessException("Dịch vụ Grooming chưa được gắn khu vực phục vụ.");
      }

      lockedResource =
          serviceResourceRepository
              .findByIdForUpdate(service.getResource().getId())
              .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu vực Grooming."));
    }

    Pet lockedPet =
        petRepository
            .findByIdForUpdate(request.getPetId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đã chọn."));

    if (!lockedPet.getOwner().getId().equals(customer.getId())) {
      throw new AccessDeniedBusinessException(
          "Thú cưng đã chọn không thuộc quyền sở hữu của khách hàng.");
    }
    if (lockedPet.isDeleted()) {
      throw new BusinessException(
          "Thú cưng đã bị xóa khỏi danh sách hoạt động, không thể đặt lịch hẹn.");
    }

    boolean petBusy =
        appointmentRepository.existsOverlappingPetAppointment(
            lockedPet.getId(), startAt, endAt, ACTIVE_STATUSES, null);
    if (petBusy) {
      throw new BookingConflictException(
          "Thú cưng '"
              + lockedPet.getName()
              + "' đã có một lịch hẹn khác trùng vào khung giờ này.");
    }

    if (service.getServiceType() == ServiceType.VET_EXAM) {
      validateDoctorAvailabilityUnderLock(
          lockedDoctor, date, startTime, endAt.toLocalTime(), startAt, endAt, null);
    } else {
      validateResourceAvailabilityUnderLock(
          lockedResource, startTime, endAt.toLocalTime(), startAt, endAt, null);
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

    Appointment saved = appointmentRepository.save(appointment);
    auditService.record("APPOINTMENT_BOOKED", "Appointment", saved.getId(), saved.getCode());
    return saved;
  }

  private void validateSlotAlignmentAndHorizon(LocalDate date, LocalTime startTime) {
    int minute = startTime.getMinute();
    if (minute != 0 && minute != 30) {
      throw new BusinessException("Giờ bắt đầu lịch hẹn phải là bội số 30 phút (:00 hoặc :30).");
    }

    LocalDateTime now = LocalDateTime.now(clock);
    LocalDateTime startAt = LocalDateTime.of(date, startTime);
    if (startAt.isBefore(now.plusMinutes(30))) {
      throw new BusinessException("Lịch hẹn phải cách thời điểm hiện tại ít nhất 30 phút.");
    }
    if (date.isAfter(now.toLocalDate().plusDays(30))) {
      throw new BusinessException("Chỉ nhận đặt lịch hẹn tối đa trước 30 ngày.");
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
    List<DoctorSchedule> shifts =
        doctorScheduleRepository.findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
            doctor.getId(), dow);

    boolean withinShift =
        shifts.stream()
            .anyMatch(
                s -> !startTime.isBefore(s.getStartTime()) && !endTime.isAfter(s.getEndTime()));
    if (!withinShift) {
      throw new BusinessException("Khung giờ đã chọn nằm ngoài ca làm việc trong ngày của bác sĩ.");
    }

    List<DoctorTimeOff> timeOffs =
        doctorTimeOffRepository.findOverlappingTimeOffs(doctor.getId(), startAt, endAt);
    if (!timeOffs.isEmpty()) {
      throw new BookingConflictException("Bác sĩ có lịch nghỉ trong khung giờ bạn chọn.");
    }

    boolean doctorBusy =
        appointmentRepository.existsOverlappingDoctorAppointment(
            doctor.getId(), startAt, endAt, ACTIVE_STATUSES, excludeAppointmentId);
    if (doctorBusy) {
      throw new BookingConflictException(
          "Khung giờ này của bác sĩ vừa có khách hàng khác đặt trước. Vui lòng chọn khung giờ khác.");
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
              + resource.getOpenTime()
              + " – "
              + resource.getCloseTime()
              + ").");
    }

    List<Appointment> active =
        appointmentRepository.findActiveByResourceAndRange(
            resource.getId(), startAt, endAt, ACTIVE_STATUSES);
    if (capacityPolicy.remaining(
            active, startAt, endAt, resource.getCapacity(), excludeAppointmentId)
        < 1) {
      throw new BookingConflictException(
          "Khu Spa Grooming đã kín đủ "
              + resource.getCapacity()
              + " chỗ trong khung giờ này. Vui lòng chọn khung giờ khác.");
    }
  }

  @Transactional
  public void cancelByCustomer(Long appointmentId, Long customerId, String cancelReason) {
    Appointment appointment = lockForUpdate(appointmentId);

    if (!appointment.getCustomer().getId().equals(customerId)) {
      throw new AccessDeniedBusinessException("Bạn không có quyền hủy lịch hẹn này.");
    }

    if (appointment.getStatus() != AppointmentStatus.PENDING
        && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
      throw new BusinessException(
          "Chỉ có thể hủy lịch hẹn đang ở trạng thái Chờ xác nhận hoặc Đã xác nhận.");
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

  @Transactional
  public Appointment confirmByDoctor(Long appointmentId, Long doctorId) {
    Appointment appointment = lockDoctorAppointment(appointmentId, doctorId);
    if (appointment.getStatus() != AppointmentStatus.PENDING) {
      throw new BusinessException("Chỉ có thể xác nhận lịch hẹn đang ở trạng thái Chờ xác nhận.");
    }
    LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    appointment.setStatus(AppointmentStatus.CONFIRMED);
    appointment.setConfirmedAt(now);
    return appointmentRepository.save(appointment);
  }

  @Transactional
  public Appointment markNoShowByDoctor(Long appointmentId, Long doctorId) {
    Appointment appointment = lockDoctorAppointment(appointmentId, doctorId);
    if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
      throw new BusinessException("Chỉ có thể đánh dấu Vắng mặt cho lịch hẹn Đã xác nhận.");
    }
    if (LocalDateTime.now(clock).isBefore(appointment.getStartAt().plusMinutes(15))) {
      throw new BusinessException("Chỉ đánh dấu vắng mặt sau giờ hẹn 15 phút.");
    }
    appointment.setStatus(AppointmentStatus.NO_SHOW);
    auditService.record("APPOINTMENT_NO_SHOW", "Appointment", appointmentId, null);
    return appointmentRepository.save(appointment);
  }

  @Transactional
  public Appointment cancelByDoctor(Long appointmentId, Long doctorId, String cancelReason) {
    Appointment appointment = lockDoctorAppointment(appointmentId, doctorId);
    if (appointment.getStatus() != AppointmentStatus.PENDING
        && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
      throw new BusinessException(
          "Chỉ có thể hủy lịch hẹn đang ở trạng thái Chờ xác nhận hoặc Đã xác nhận.");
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

  @Transactional(readOnly = true)
  public Appointment requireDoctorAppointment(Long appointmentId, Long doctorId) {
    Appointment appointment =
        appointmentRepository
            .findWithDetailsById(appointmentId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + appointmentId));
    if (appointment.getDoctor() == null || !appointment.getDoctor().getId().equals(doctorId)) {
      throw new AccessDeniedBusinessException("Lịch hẹn này không thuộc phân công của bạn.");
    }
    return appointment;
  }

  public List<AppointmentStatus> getAllowedNextStatusesForAdmin(Appointment appointment) {
    return switch (appointment.getStatus()) {
      case PENDING -> List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED);
      case CONFIRMED ->
          List.of(
              AppointmentStatus.CHECKED_IN, AppointmentStatus.NO_SHOW, AppointmentStatus.CANCELLED);
      case CHECKED_IN -> List.of(AppointmentStatus.IN_PROGRESS, AppointmentStatus.CANCELLED);
      case IN_PROGRESS ->
          appointment.getService().getServiceType() == ServiceType.GROOMING
              ? List.of(AppointmentStatus.COMPLETED)
              : List.of();
      case COMPLETED, CANCELLED, NO_SHOW -> List.of();
    };
  }

  @Transactional
  public Appointment updateStatusByAdmin(
      Long appointmentId, AppointmentStatus targetStatus, String cancelReason) {
    Appointment appointment = lockForUpdate(appointmentId);

    if (!getAllowedNextStatusesForAdmin(appointment).contains(targetStatus)) {
      throw new BusinessException("Không thể chuyển lịch hẹn sang trạng thái đã chọn.");
    }
    LocalDateTime now = LocalDateTime.now(clock);
    if (targetStatus == AppointmentStatus.NO_SHOW
        && now.isBefore(appointment.getStartAt().plusMinutes(15))) {
      throw new BusinessException("Chỉ đánh dấu vắng mặt sau giờ hẹn 15 phút.");
    }
    if (targetStatus == AppointmentStatus.CHECKED_IN
        && now.isBefore(appointment.getStartAt().minusMinutes(30))) {
      throw new BusinessException("Tiếp nhận khách từ 30 phút trước giờ hẹn.");
    }
    if (targetStatus == AppointmentStatus.IN_PROGRESS && now.isBefore(appointment.getStartAt())) {
      throw new BusinessException("Chưa đến giờ bắt đầu dịch vụ.");
    }
    appointment.setStatus(targetStatus);
    if (targetStatus == AppointmentStatus.CONFIRMED) appointment.setConfirmedAt(now);
    if (targetStatus == AppointmentStatus.CHECKED_IN) appointment.setCheckedInAt(now);
    if (targetStatus == AppointmentStatus.COMPLETED) appointment.setCompletedAt(now);
    if (targetStatus == AppointmentStatus.CANCELLED) {
      appointment.setCancelledAt(now);
      appointment.setCancelReason(
          cancelReason == null ? "Nhân viên hủy lịch" : cancelReason.trim());
    }
    auditService.record("APPOINTMENT_" + targetStatus, "Appointment", appointmentId, cancelReason);
    return appointmentRepository.save(appointment);
  }

  private Appointment lockDoctorAppointment(Long appointmentId, Long doctorId) {
    Appointment appointment = lockForUpdate(appointmentId);
    if (appointment.getDoctor() == null || !appointment.getDoctor().getId().equals(doctorId)) {
      throw new AccessDeniedBusinessException("Lịch hẹn không được phân công cho bạn.");
    }
    return appointment;
  }

  @Transactional
  public Appointment advanceByDoctor(Long appointmentId, Long doctorId, AppointmentStatus target) {
    lockDoctorAppointment(appointmentId, doctorId);
    if (target != AppointmentStatus.CHECKED_IN && target != AppointmentStatus.IN_PROGRESS) {
      throw new BusinessException("Trạng thái không hợp lệ.");
    }
    return updateStatusByAdmin(appointmentId, target, null);
  }

  @Transactional
  public Appointment rescheduleByCustomer(
      Long appointmentId, Long customerId, BookingRequest request) {
    userRepository.findByIdForUpdate(customerId).orElseThrow();
    Appointment snapshot = appointmentRepository.findWithDetailsById(appointmentId).orElseThrow();
    if (!snapshot.getCustomer().getId().equals(customerId))
      throw new AccessDeniedBusinessException("Bạn không có quyền đổi lịch hẹn này.");
    if (snapshot.getDoctor() != null) {
      if (request.getDoctorId() == null) request.setDoctorId(snapshot.getDoctor().getId());
      java.util.stream.Stream.of(snapshot.getDoctor().getId(), request.getDoctorId())
          .distinct()
          .sorted()
          .forEach(id -> doctorProfileRepository.findByIdForUpdate(id).orElseThrow());
    }
    Appointment original = lockForUpdate(appointmentId);
    if (!original.getCustomer().getId().equals(customerId))
      throw new AccessDeniedBusinessException("Bạn không có quyền đổi lịch hẹn này.");
    if (!List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)
            .contains(original.getStatus())
        || !original.getStartAt().isAfter(LocalDateTime.now(clock))) {
      throw new BusinessException("Chỉ đổi lịch chưa đến giờ và chưa được tiếp nhận.");
    }
    request.setPetId(original.getPet().getId());
    request.setServiceId(original.getService().getId());
    original.setStatus(AppointmentStatus.CANCELLED);
    original.setCancelledAt(LocalDateTime.now(clock));
    original.setCancelReason("Đổi sang lịch mới");
    appointmentRepository.saveAndFlush(original);
    Appointment replacement =
        createAppointmentInternal(original.getCustomer(), original.getCustomer(), request, false);
    original.setCancelReason("Đổi sang lịch " + replacement.getCode());
    auditService.record(
        "APPOINTMENT_RESCHEDULED", "Appointment", original.getId(), replacement.getCode());
    return replacement;
  }

  @Transactional
  public Appointment lockForUpdate(Long appointmentId) {
    Appointment snapshot =
        appointmentRepository
            .findWithDetailsById(appointmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn."));
    if (snapshot.getDoctor() != null)
      doctorProfileRepository.findByIdForUpdate(snapshot.getDoctor().getId()).orElseThrow();
    if (snapshot.getResource() != null)
      serviceResourceRepository.findByIdForUpdate(snapshot.getResource().getId()).orElseThrow();
    petRepository.findByIdForUpdate(snapshot.getPet().getId()).orElseThrow();
    Appointment locked = appointmentRepository.findByIdForUpdate(appointmentId).orElseThrow();
    entityManager.refresh(locked);
    return locked;
  }
}
