package com.cuncung.customer.infrastructure.persistence;

import com.cuncung.customer.domain.Pet;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PetRepository extends JpaRepository<Pet, Long> {

  List<Pet> findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(Long ownerId);

  Optional<Pet> findByIdAndOwner_IdAndDeletedFalse(Long id, Long ownerId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT p FROM Pet p JOIN FETCH p.owner WHERE p.id = :id AND p.deleted = false")
  Optional<Pet> findByIdForUpdate(@Param("id") Long id);
}
