package com.cuncung.service;

import com.cuncung.dto.request.TimeOffRequest;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.DoctorSchedule;
import com.cuncung.entity.DoctorTimeOff;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BookingConflictException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.DoctorScheduleRepository;
import com.cuncung.repository.DoctorTimeOffRepository;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ quản lý Ca làm việc trong tuần (DoctorSchedule) và Khoảng nghỉ phép (DoctorTimeOff) của Bác sĩ.
 */
@Service
@RequiredArgsConstructor
public class DoctorScheduleService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final DoctorTimeOffRepository doctorTimeOffRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional(readOnly = true)
    public List<DoctorSchedule> getSchedulesByDoctor(Long doctorId) {
        return doctorScheduleRepository.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctorId);
    }

    @Transactional(readOnly = true)
    public List<DoctorTimeOff> getTimeOffsByDoctor(Long doctorId) {
        return doctorTimeOffRepository.findByDoctor_IdOrderByStartAtDesc(doctorId);
    }

    /**
     * Bác sĩ đăng ký khoảng nghỉ phép / bận đột xuất.
     * Kiểm tra không trùng với lịch hẹn PENDING / CONFIRMED đã nhận của bác sĩ.
     */
    @Transactional
    public DoctorTimeOff addTimeOff(Long doctorId, TimeOffRequest request) {
        DoctorProfile doctor = doctorProfileRepository.findByIdForUpdate(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));

        LocalDateTime startAt = request.getStartAt().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime endAt = request.getEndAt().truncatedTo(ChronoUnit.MINUTES);

        if (!endAt.isAfter(startAt)) {
            throw new BusinessException("Thời điểm kết thúc nghỉ phải sau thời điểm bắt đầu nghỉ.");
        }

        boolean hasActiveAppointments = appointmentRepository.existsOverlappingDoctorAppointment(
                doctor.getId(),
                startAt,
                endAt,
                AvailabilityService.ACTIVE_APPOINTMENT_STATUSES,
                null);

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
        return doctorTimeOffRepository.save(timeOff);
    }

    @Transactional
    public void deleteTimeOff(Long timeOffId, Long doctorId) {
        DoctorTimeOff timeOff = doctorTimeOffRepository.findById(timeOffId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch nghỉ."));
        if (!timeOff.getDoctor().getId().equals(doctorId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền xóa lịch nghỉ này.");
        }
        doctorTimeOffRepository.delete(timeOff);
    }

    @Transactional
    public void toggleAcceptingAppointments(Long doctorId) {
        DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ bác sĩ."));
        doctor.setAcceptingAppointments(!doctor.isAcceptingAppointments());
        doctorProfileRepository.save(doctor);
    }
}

