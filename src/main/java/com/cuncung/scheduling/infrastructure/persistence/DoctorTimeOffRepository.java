package com.cuncung.scheduling.infrastructure.persistence;

import com.cuncung.scheduling.domain.DoctorTimeOff;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorTimeOffRepository extends JpaRepository<DoctorTimeOff, Long> {

  List<DoctorTimeOff> findByDoctor_IdOrderByStartAtDesc(Long doctorId);

  @Query(
      """
            SELECT t FROM DoctorTimeOff t
            WHERE t.doctor.id = :doctorId
              AND t.startAt < :rangeEnd
              AND t.endAt > :rangeStart
            ORDER BY t.startAt ASC
            """)
  List<DoctorTimeOff> findOverlappingTimeOffs(
      @Param("doctorId") Long doctorId,
      @Param("rangeStart") LocalDateTime rangeStart,
      @Param("rangeEnd") LocalDateTime rangeEnd);
}
