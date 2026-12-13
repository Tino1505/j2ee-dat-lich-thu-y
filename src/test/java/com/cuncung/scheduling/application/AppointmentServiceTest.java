package com.cuncung.scheduling.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.cuncung.customer.domain.Pet;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.application.CodeGenerator;
import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BookingConflictException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.scheduling.application.dto.request.BookingRequest;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.domain.DoctorSchedule;
import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceResource;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorScheduleRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorTimeOffRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceItemRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceResourceRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

  @Mock private AppointmentRepository appointmentRepository;
  @Mock private ServiceItemRepository serviceItemRepository;
  @Mock private DoctorProfileRepository doctorProfileRepository;
  @Mock private DoctorScheduleRepository doctorScheduleRepository;
  @Mock private DoctorTimeOffRepository doctorTimeOffRepository;
  @Mock private ServiceResourceRepository serviceResourceRepository;
  @Mock private PetRepository petRepository;
  @Mock private UserRepository userRepository;

  private Clock fixedClock;
  private AppointmentService appointmentService;

  @BeforeEach
  void setUp() {
    fixedClock =
        Clock.fixed(
            Instant.parse("2026-11-14T02:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh")); // 09:00 VN
    appointmentService =
        new AppointmentService(
            appointmentRepository,
            serviceItemRepository,
            doctorProfileRepository,
            doctorScheduleRepository,
            doctorTimeOffRepository,
            serviceResourceRepository,
            petRepository,
            userRepository,
            new CodeGenerator(fixedClock),
            fixedClock,
            new ResourceCapacityPolicy(),
            org.mockito.Mockito.mock(AuditService.class));
  }

  @Test
  @DisplayName("Khách đặt lịch khám bác sĩ thành công: trạng thái khởi tạo PENDING")
  void customerBooksVetExamSuccessfully() {
    User customer = customer(4L, true);
    ServiceItem vetService = vetService(1L);
    DoctorProfile doctor = doctor(1L);
    Pet pet = pet(1L, customer);

    LocalDate bookingDate = LocalDate.now(fixedClock).plusDays(2);
    DoctorSchedule shift = new DoctorSchedule();
    shift.setStartTime(LocalTime.of(8, 0));
    shift.setEndTime(LocalTime.of(12, 0));
    shift.setActive(true);

    when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
    when(serviceItemRepository.findById(1L)).thenReturn(Optional.of(vetService));
    when(doctorProfileRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(doctor));
    when(petRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(pet));
    when(appointmentRepository.existsOverlappingPetAppointment(
            eq(1L), any(), any(), any(), eq(null)))
        .thenReturn(false);
    when(doctorScheduleRepository.findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
            1L, bookingDate.getDayOfWeek().getValue()))
        .thenReturn(List.of(shift));
    when(doctorTimeOffRepository.findOverlappingTimeOffs(eq(1L), any(), any()))
        .thenReturn(List.of());
    when(appointmentRepository.existsOverlappingDoctorAppointment(
            eq(1L), any(), any(), any(), eq(null)))
        .thenReturn(false);
    when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

    BookingRequest req = new BookingRequest();
    req.setServiceId(1L);
    req.setDoctorId(1L);
    req.setPetId(1L);
    req.setBookingDate(bookingDate);
    req.setStartTime(LocalTime.of(9, 30));

    Appointment created = appointmentService.bookByCustomer(4L, req);

    assertThat(created.getStatus()).isEqualTo(AppointmentStatus.PENDING);
    assertThat(created.getPrice()).isEqualByComparingTo("150000");
    assertThat(created.getStartAt()).isEqualTo(bookingDate.atTime(9, 30));
    assertThat(created.getEndAt()).isEqualTo(bookingDate.atTime(10, 0));
  }

  @Test
  @DisplayName(
      "Bác sĩ đặt lịch giúp khách qua điện thoại lưu thẳng trạng thái CONFIRMED (BR-APT-20)")
  void staffBooksPhoneAppointmentAutoConfirms() {
    User doctorUser = new User();
    doctorUser.setId(2L);
    doctorUser.setEnabled(true);
    com.cuncung.identity.domain.Role staffRole = new com.cuncung.identity.domain.Role();
    staffRole.setName(com.cuncung.identity.domain.RoleName.ROLE_DOCTOR);
    doctorUser.setRole(staffRole);

    User customer = customer(4L, false);
    ServiceItem vetService = vetService(1L);
    DoctorProfile doctor = doctor(1L);
    Pet pet = pet(1L, customer);

    LocalDate bookingDate = LocalDate.now(fixedClock).plusDays(2);
    DoctorSchedule shift = new DoctorSchedule();
    shift.setStartTime(LocalTime.of(8, 0));
    shift.setEndTime(LocalTime.of(12, 0));
    shift.setActive(true);

    when(userRepository.findById(2L)).thenReturn(Optional.of(doctorUser));
    when(doctorProfileRepository.findById(1L)).thenReturn(Optional.of(doctor));
    when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
    when(serviceItemRepository.findById(1L)).thenReturn(Optional.of(vetService));
    when(doctorProfileRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(doctor));
    when(petRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(pet));
    when(doctorScheduleRepository.findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
            1L, bookingDate.getDayOfWeek().getValue()))
        .thenReturn(List.of(shift));
    when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

    BookingRequest req = new BookingRequest();
    req.setServiceId(1L);
    req.setDoctorId(1L);
    req.setPetId(1L);
    req.setBookingDate(bookingDate);
    req.setStartTime(LocalTime.of(10, 0));

    Appointment created = appointmentService.bookByStaffForCustomer(2L, 4L, req);
    assertThat(created.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
    assertThat(created.getConfirmedAt()).isNotNull();
  }

  @Test
  @DisplayName("Chặn đặt lịch khi giờ bắt đầu không phải bội số 30 phút")
  void throwsWhenStartTimeNotAlignedTo30Minutes() {
    User customer = customer(4L, true);
    ServiceItem vetService = vetService(1L);

    when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
    when(serviceItemRepository.findById(1L)).thenReturn(Optional.of(vetService));

    BookingRequest req = new BookingRequest();
    req.setServiceId(1L);
    req.setDoctorId(1L);
    req.setPetId(1L);
    req.setBookingDate(LocalDate.now(fixedClock).plusDays(1));
    req.setStartTime(LocalTime.of(9, 15));

    assertThatThrownBy(() -> appointmentService.bookByCustomer(4L, req))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("30 phút");
  }

  @Test
  @DisplayName("Chặn đặt lịch khi thú cưng không thuộc quyền sở hữu khách hàng")
  void throwsWhenPetBelongsToAnotherUser() {
    User customer = customer(4L, true);
    User otherOwner = customer(5L, true);
    ServiceItem vetService = vetService(1L);
    DoctorProfile doctor = doctor(1L);
    Pet otherPet = pet(3L, otherOwner);

    when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
    when(serviceItemRepository.findById(1L)).thenReturn(Optional.of(vetService));
    when(doctorProfileRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(doctor));
    when(petRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(otherPet));

    BookingRequest req = new BookingRequest();
    req.setServiceId(1L);
    req.setDoctorId(1L);
    req.setPetId(3L);
    req.setBookingDate(LocalDate.now(fixedClock).plusDays(1));
    req.setStartTime(LocalTime.of(10, 0));

    assertThatThrownBy(() -> appointmentService.bookByCustomer(4L, req))
        .isInstanceOf(AccessDeniedBusinessException.class);
  }

  @Test
  @DisplayName("Chặn đặt lịch Grooming khi khu vực đã kín chỗ (activeCount >= capacity, BR-GRM-03)")
  void throwsWhenGroomingCapacityIsFull() {
    User customer = customer(4L, true);
    ServiceResource resource = new ServiceResource();
    resource.setId(1L);
    resource.setCapacity(2);
    resource.setOpenTime(LocalTime.of(8, 0));
    resource.setCloseTime(LocalTime.of(18, 0));
    resource.setActive(true);

    ServiceItem groomingService = new ServiceItem();
    groomingService.setId(4L);
    groomingService.setServiceType(ServiceType.GROOMING);
    groomingService.setResource(resource);
    groomingService.setDurationMinutes(60);
    groomingService.setPrice(new BigDecimal("180000"));
    groomingService.setActive(true);

    Pet pet = pet(1L, customer);

    when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
    when(serviceItemRepository.findById(4L)).thenReturn(Optional.of(groomingService));
    when(serviceResourceRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(resource));
    when(petRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(pet));
    when(appointmentRepository.existsOverlappingPetAppointment(
            eq(1L), any(), any(), any(), eq(null)))
        .thenReturn(false);
    Appointment first = new Appointment();
    first.setStartAt(LocalDate.now(fixedClock).plusDays(2).atTime(10, 0));
    first.setEndAt(first.getStartAt().plusHours(1));
    Appointment second = new Appointment();
    second.setStartAt(first.getStartAt());
    second.setEndAt(first.getEndAt());
    when(appointmentRepository.findActiveByResourceAndRange(eq(1L), any(), any(), any()))
        .thenReturn(java.util.List.of(first, second));

    BookingRequest req = new BookingRequest();
    req.setServiceId(4L);
    req.setPetId(1L);
    req.setBookingDate(LocalDate.now(fixedClock).plusDays(2));
    req.setStartTime(LocalTime.of(10, 0));

    assertThatThrownBy(() -> appointmentService.bookByCustomer(4L, req))
        .isInstanceOf(BookingConflictException.class)
        .hasMessageContaining("kín");
  }

  private User customer(Long id, boolean phoneVerified) {
    User u = new User();
    u.setId(id);
    com.cuncung.identity.domain.Role role = new com.cuncung.identity.domain.Role();
    role.setName(com.cuncung.identity.domain.RoleName.ROLE_CUSTOMER);
    u.setRole(role);
    u.setPhoneVerified(phoneVerified);
    u.setEnabled(true);
    return u;
  }

  private DoctorProfile doctor(Long id) {
    User docUser = new User();
    docUser.setId(2L);
    docUser.setEnabled(true);
    DoctorProfile d = new DoctorProfile();
    d.setId(id);
    d.setUser(docUser);
    d.setAcceptingAppointments(true);
    return d;
  }

  private ServiceItem vetService(Long id) {
    ServiceItem s = new ServiceItem();
    s.setId(id);
    s.setName("Khám tổng quát");
    s.setServiceType(ServiceType.VET_EXAM);
    s.setDurationMinutes(30);
    s.setPrice(new BigDecimal("150000"));
    s.setActive(true);
    return s;
  }

  private Pet pet(Long id, User owner) {
    Pet p = new Pet();
    p.setId(id);
    p.setName("Milo");
    p.setOwner(owner);
    p.setDeleted(false);
    return p;
  }
}
