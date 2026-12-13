package com.cuncung.identity.application;

import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.error.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.platform.presentation.error.*;
import com.cuncung.scheduling.application.AvailabilityService;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserManagementService {
  private final UserRepository users;
  private final DoctorProfileRepository doctors;
  private final AppointmentRepository appointments;
  private final AuditService audit;
  private final Clock clock;

  @Transactional
  public void toggle(Long id) {
    var existing =
        users
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng."));
    if (existing.getRole().getName() == RoleName.ROLE_ADMIN)
      throw new BusinessException("Tài khoản quản trị được bảo vệ.");
    if (existing.getRole().getName() == RoleName.ROLE_DOCTOR) {
      var doctor = doctors.findByUser_Id(id).orElseThrow();
      doctors.findByIdForUpdate(doctor.getId()).orElseThrow();
      if (existing.isEnabled()
          && !appointments
              .findActiveByDoctorAndRange(
                  doctor.getId(),
                  LocalDateTime.now(clock),
                  LocalDateTime.now(clock).plusYears(1),
                  AvailabilityService.ACTIVE_APPOINTMENT_STATUSES)
              .isEmpty())
        throw new BusinessException(
            "Bác sĩ còn lịch hẹn. Điều phối các lịch này trước khi khóa tài khoản.");
    }
    var user = users.findByIdForUpdate(id).orElseThrow();
    user.setEnabled(!user.isEnabled());
    audit.record("USER_ACCESS_CHANGED", "User", id, user.isEnabled() ? "Mở khóa" : "Khóa");
  }
}
