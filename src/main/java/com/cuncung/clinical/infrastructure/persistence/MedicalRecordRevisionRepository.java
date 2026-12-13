package com.cuncung.clinical.infrastructure.persistence;

import com.cuncung.clinical.domain.MedicalRecordRevision;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalRecordRevisionRepository
    extends JpaRepository<MedicalRecordRevision, Long> {
  List<MedicalRecordRevision> findByRecordIdOrderByIdDesc(Long recordId);
}
