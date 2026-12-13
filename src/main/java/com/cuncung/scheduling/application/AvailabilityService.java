package com.cuncung.scheduling.application;

import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.application.dto.response.TimeSlotView;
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
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

  public static final List<AppointmentStatus> ACTIVE_APPOINTMENT_STATUSES =
      List.of(
          AppointmentStatus.PENDING,
          AppointmentStatus.CONFIRMED,
          AppointmentStatus.CHECKED_IN,
          AppointmentStatus.IN_PROGRESS);

  private final ServiceItemRepository serviceItemRepository;
  private final DoctorProfileRepository doctorProfileRepository;
  private final DoctorScheduleRepository doctorScheduleRepository;
  private final DoctorTimeOffRepository doctorTimeOffRepository;
  private final AppointmentRepository appointmentRepository;
  private final Clock clock;
  private final ResourceCapacityPolicy capacityPolicy;

  @Transactional(readOnly = true)
  public List<TimeSlotView> getSlotsForDate(Long serviceId, Long doctorId, LocalDate date) {
    if (serviceId == null
        || date == null
        || date.isBefore(LocalDate.now(clock))
        || date.isAfter(LocalDate.now(clock).plusDays(30))) {
      return List.of();
    }

    ServiceItem service =
        serviceItemRepository
            .findById(serviceId)
            .filter(ServiceItem::isActive)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ."));

    if (service.getServiceType() == ServiceType.VET_EXAM) {
      if (doctorId == null) {
        return List.of();
      }
      return computeDoctorSlots(service, doctorId, date);
    } else {
      return computeGroomingSlots(service, date);
    }
  }

  private List<TimeSlotView> computeDoctorSlots(
      ServiceItem service, Long doctorId, LocalDate date) {
    DoctorProfile doctor =
        doctorProfileRepository
            .findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ."));

    if (!doctor.isAcceptingAppointments() || !doctor.getUser().isEnabled()) {
      return List.of();
    }

    int dayOfWeek = date.getDayOfWeek().getValue();
    List<DoctorSchedule> shifts =
        doctorScheduleRepository.findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
            doctorId, dayOfWeek);
    if (shifts.isEmpty()) {
      return List.of();
    }

    LocalDateTime dayStart = date.atStartOfDay();
    LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
    List<DoctorTimeOff> timeOffs =
        doctorTimeOffRepository.findOverlappingTimeOffs(doctorId, dayStart, dayEnd);
    List<Appointment> activeAppointments =
        appointmentRepository.findActiveByDoctorAndRange(
            doctorId, dayStart, dayEnd, ACTIVE_APPOINTMENT_STATUSES);

    LocalDateTime earliestAllowed = LocalDateTime.now(clock).plusMinutes(30);
    int duration = service.getDurationMinutes();
    List<TimeSlotView> slots = new ArrayList<>();

    for (DoctorSchedule shift : shifts) {
      LocalTime cursor = shift.getStartTime();
      while (!date.atTime(cursor).plusMinutes(duration).isAfter(date.atTime(shift.getEndTime()))) {
        LocalTime slotEnd = cursor.plusMinutes(duration);
        LocalDateTime startDt = LocalDateTime.of(date, cursor);
        LocalDateTime endDt = LocalDateTime.of(date, slotEnd);

        boolean isPast = startDt.isBefore(earliestAllowed);
        boolean inTimeOff =
            timeOffs.stream()
                .anyMatch(
                    off -> off.getStartAt().isBefore(endDt) && off.getEndAt().isAfter(startDt));
        boolean isBooked =
            activeAppointments.stream()
                .anyMatch(
                    apt -> apt.getStartAt().isBefore(endDt) && apt.getEndAt().isAfter(startDt));

        if (isPast) {
          slots.add(new TimeSlotView(cursor, slotEnd, false, 0, "Đã qua giờ đặt"));
        } else if (inTimeOff) {
          slots.add(new TimeSlotView(cursor, slotEnd, false, 0, "Bác sĩ nghỉ"));
        } else if (isBooked) {
          slots.add(new TimeSlotView(cursor, slotEnd, false, 0, "Đã có lịch khám"));
        } else {
          slots.add(new TimeSlotView(cursor, slotEnd, true, 1, "Còn trống"));
        }
        cursor = cursor.plusMinutes(30);
      }
    }
    return slots;
  }

  private List<TimeSlotView> computeGroomingSlots(ServiceItem service, LocalDate date) {
    ServiceResource resource = service.getResource();
    if (resource == null || !resource.isActive()) {
      return List.of();
    }

    LocalDateTime dayStart = date.atStartOfDay();
    LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
    List<Appointment> activeAppointments =
        appointmentRepository.findActiveByResourceAndRange(
            resource.getId(), dayStart, dayEnd, ACTIVE_APPOINTMENT_STATUSES);

    LocalDateTime earliestAllowed = LocalDateTime.now(clock).plusMinutes(30);
    int duration = service.getDurationMinutes();
    int capacity = resource.getCapacity();
    List<TimeSlotView> slots = new ArrayList<>();

    LocalTime cursor = resource.getOpenTime();
    while (!date.atTime(cursor)
        .plusMinutes(duration)
        .isAfter(date.atTime(resource.getCloseTime()))) {
      LocalTime slotEnd = cursor.plusMinutes(duration);
      LocalDateTime startDt = LocalDateTime.of(date, cursor);
      LocalDateTime endDt = LocalDateTime.of(date, slotEnd);

      boolean isPast = startDt.isBefore(earliestAllowed);
      int remaining = capacityPolicy.remaining(activeAppointments, startDt, endDt, capacity, null);

      if (isPast) {
        slots.add(new TimeSlotView(cursor, slotEnd, false, 0, "Đã qua giờ đặt"));
      } else if (remaining <= 0) {
        slots.add(
            new TimeSlotView(
                cursor, slotEnd, false, 0, "Đã kín " + capacity + "/" + capacity + " chỗ"));
      } else {
        slots.add(
            new TimeSlotView(
                cursor, slotEnd, true, remaining, "Còn " + remaining + "/" + capacity + " chỗ"));
      }
      cursor = cursor.plusMinutes(30);
    }
    return slots;
  }
}
