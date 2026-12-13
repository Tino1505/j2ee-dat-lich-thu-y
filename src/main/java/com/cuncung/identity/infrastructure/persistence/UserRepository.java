package com.cuncung.identity.infrastructure.persistence;

import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.domain.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT e FROM User e WHERE e.id = :id")
  Optional<User> findByIdForUpdate(@Param("id") Long id);

  @EntityGraph(attributePaths = {"role"})
  Optional<User> findByEmailIgnoreCase(String email);

  Optional<User> findByPhone(String phone);

  boolean existsByEmailIgnoreCase(String email);

  boolean existsByPhone(String phone);

  boolean existsByPhoneAndIdNot(String phone, Long id);

  List<User> findByRole_NameOrderByCreatedAtDesc(RoleName roleName);

  @Query(
      """
            SELECT u FROM User u
            JOIN FETCH u.role r
            WHERE (:roleName IS NULL OR r.name = :roleName)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(u.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR COALESCE(u.phone, '') LIKE CONCAT('%', :keyword, '%'))
            """)
  Page<User> searchUsers(
      @Param("roleName") RoleName roleName, @Param("keyword") String keyword, Pageable pageable);

  long countByRole_Name(RoleName roleName);
}
