package com.cuncung.scheduling.application;

import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BookingConflictException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.scheduling.application.dto.request.DoctorScheduleRequest;
import com.cuncung.scheduling.application.dto.request.TimeOffRequest;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.domain.DoctorSchedule;
import com.cuncung.scheduling.domain.DoctorTimeOff;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorScheduleRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorTimeOffRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorScheduleService {

  private final DoctorProfileRepository doctorProfileRepository;
  private final DoctorScheduleRepository doctorScheduleRepository;
  private final DoctorTimeOffRepository doctorTimeOffRepository;
  private final AppointmentRepository appointmentRepository;
  private final Clock clock;

  @Transactional(readOnly = true)
  public List<DoctorSchedule> getSchedulesByDoctor(Long doctorId) {
    return doctorScheduleRepository.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctorId);
  }

  @Transactional
  public DoctorSchedule addSchedule(Long doctorId, DoctorScheduleRequest request) {
    DoctorProfile doctor =
        doctorProfileRepository
            .findByIdForUpdate(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

    LocalTime startTime = request.getStartTime().truncatedTo(ChronoUnit.MINUTES);
    LocalTime endTime = request.getEndTime().truncatedTo(ChronoUnit.MINUTES);

    if (startTime.getMinute() % 30 != 0 || endTime.getMinute() % 30 != 0) {
      throw new BusinessException("Giờ trực phải theo bước 30 phút.");
    }
    if (!endTime.isAfter(startTime)) {
      throw new BusinessException("Giờ kết thúc ca phải sau giờ bắt đầu ca.");
    }
    if (Duration.between(startTime, endTime).toMinutes() < 30) {
      throw new BusinessException("Thời lượng mỗi ca làm việc phải tối thiểu 30 phút.");
    }

    List<DoctorSchedule> sameDayShifts =
        doctorScheduleRepository.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctorId).stream()
            .filter(s -> s.getDayOfWeek().equals(request.getDayOfWeek()))
            .toList();

    boolean overlaps =
        sameDayShifts.stream()
            .anyMatch(s -> s.getStartTime().isBefore(endTime) && s.getEndTime().isAfter(startTime));
    if (overlaps) {
      throw new BookingConflictException(
          "Khung giờ ca làm việc bị trùng hoặc giao nhau với ca đã có trong cùng ngày.");
    }

    DoctorSchedule schedule = new DoctorSchedule();
    schedule.setDoctor(doctor);
    schedule.setDayOfWeek(request.getDayOfWeek());
    schedule.setStartTime(startTime);
    schedule.setEndTime(endTime);
    schedule.setActive(true);
    return doctorScheduleRepository.save(schedule);
  }

  @Transactional
  public DoctorSchedule toggleScheduleActive(Long scheduleId, Long doctorId) {
    doctorProfileRepository
        .findByIdForUpdate(doctorId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ."));
    DoctorSchedule schedule = requireOwnedSchedule(scheduleId, doctorId);
    if (schedule.isActive()) {
      ensureNoUpcomingAppointmentsInShift(doctorId, schedule);
    }
    schedule.setActive(!schedule.isActive());
    return doctorScheduleRepository.save(schedule);
  }

  @Transactional
  public void deleteSchedule(Long scheduleId, Long doctorId) {
    doctorProfileRepository
        .findByIdForUpdate(doctorId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ."));
    DoctorSchedule schedule = requireOwnedSchedule(scheduleId, doctorId);
    ensureNoUpcomingAppointmentsInShift(doctorId, schedule);
    doctorScheduleRepository.delete(schedule);
  }

  private DoctorSchedule requireOwnedSchedule(Long scheduleId, Long doctorId) {
    DoctorSchedule schedule =
        doctorScheduleRepository
            .findById(scheduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ca làm việc."));
    if (!schedule.getDoctor().getId().equals(doctorId)) {
      throw new AccessDeniedBusinessException(
          "Bạn không có quyền thao tác trên ca làm việc của bác sĩ khác.");
    }
    return schedule;
  }

  private void ensureNoUpcomingAppointmentsInShift(Long doctorId, DoctorSchedule schedule) {
    LocalDateTime now = LocalDateTime.now(clock);
    List<Appointment> upcoming =
        appointmentRepository.findActiveByDoctorAndRange(
            doctorId, now, now.plusYears(1), AvailabilityService.ACTIVE_APPOINTMENT_STATUSES);

    boolean conflict =
        upcoming.stream()
            .anyMatch(
                apt -> {
                  int aptDow = apt.getStartAt().getDayOfWeek().getValue();
                  if (aptDow != schedule.getDayOfWeek()) {
                    return false;
                  }
                  LocalTime aptStart = apt.getStartAt().toLocalTime();
                  LocalTime aptEnd = apt.getEndAt().toLocalTime();
                  return aptStart.isBefore(schedule.getEndTime())
                      && aptEnd.isAfter(schedule.getStartTime());
                });

    if (conflict) {
      throw new BookingConflictException(
          "Không thể tạm tắt hoặc xóa ca làm việc này vì đang có lịch hẹn sắp tới đã được đặt trong ca.");
    }
  }

  @Transactional(readOnly = true)
  public List<DoctorTimeOff> getTimeOffsByDoctor(Long doctorId) {
    return doctorTimeOffRepository.findByDoctor_IdOrderByStartAtDesc(doctorId);
  }

  @Transactional
  public DoctorTimeOff addTimeOff(Long doctorId, TimeOffRequest request) {
    DoctorProfile doctor =
        doctorProfileRepository
            .findByIdForUpdate(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

    LocalDateTime startAt = request.getStartAt().truncatedTo(ChronoUnit.MINUTES);
    LocalDateTime endAt = request.getEndAt().truncatedTo(ChronoUnit.MINUTES);

    if (!endAt.isAfter(startAt)) {
      throw new BusinessException("Thời điểm kết thúc nghỉ phải sau thời điểm bắt đầu nghỉ.");
    }

    boolean hasActiveAppointments =
        appointmentRepository.existsOverlappingDoctorAppointment(
            doctor.getId(), startAt, endAt, AvailabilityService.ACTIVE_APPOINTMENT_STATUSES, null);

    if (hasActiveAppointments) {
      throw new BookingConflictException(
          "Bạn đang có lịch khám Chờ xác nhận hoặc Đã xác nhận trong khoảng thời gian này. "
              + "Vui lòng xử lý hoặc hủy các lịch khám đó trước khi đăng ký nghỉ.");
    }

    DoctorTimeOff timeOff = new DoctorTimeOff();
    timeOff.setDoctor(doctor);
    timeOff.setStartAt(startAt);
    timeOff.setEndAt(endAt);
    timeOff.setReason(request.getReason().trim());
    timeOff.setCreatedBy(doctor.getUser());
    return doctorTimeOffRepository.save(timeOff);
  }

  @Transactional
  public void deleteTimeOff(Long timeOffId, Long doctorId) {
    DoctorTimeOff timeOff =
        doctorTimeOffRepository
            .findById(timeOffId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch nghỉ."));
    if (!timeOff.getDoctor().getId().equals(doctorId)) {
      throw new AccessDeniedBusinessException("Bạn không có quyền xóa lịch nghỉ này.");
    }
    doctorTimeOffRepository.delete(timeOff);
  }

  @Transactional
  public void toggleAcceptingAppointments(Long doctorId) {
    doctorProfileRepository
        .findByIdForUpdate(doctorId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ."));
    DoctorProfile doctor =
        doctorProfileRepository
            .findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
    doctor.setAcceptingAppointments(!doctor.isAcceptingAppointments());
    doctorProfileRepository.save(doctor);
  }
}
