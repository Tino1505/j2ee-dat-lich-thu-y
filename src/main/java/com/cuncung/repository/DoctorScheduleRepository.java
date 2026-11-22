package com.cuncung.repository;

import com.cuncung.entity.DoctorSchedule;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng doctor_schedules (ca làm việc hằng tuần của bác sĩ).
 */
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

    @EntityGraph(attributePaths = {"doctor"})
    List<DoctorSchedule> findAllByOrderByDoctor_IdAscDayOfWeekAscStartTimeAsc();

    List<DoctorSchedule> findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(Long doctorId);

    List<DoctorSchedule> findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
            Long doctorId, Integer dayOfWeek);
}

