package com.cuncung.scheduling.infrastructure.persistence;

import com.cuncung.scheduling.domain.DoctorSchedule;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

  @EntityGraph(attributePaths = {"doctor"})
  List<DoctorSchedule> findAllByOrderByDoctor_IdAscDayOfWeekAscStartTimeAsc();

  List<DoctorSchedule> findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(Long doctorId);

  List<DoctorSchedule> findByDoctor_IdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
      Long doctorId, Integer dayOfWeek);
}
