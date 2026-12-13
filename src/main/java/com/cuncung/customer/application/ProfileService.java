package com.cuncung.customer.application;

import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.application.dto.request.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.application.dto.request.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.application.dto.request.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.application.dto.request.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.platform.presentation.error.*;
import com.cuncung.scheduling.application.dto.request.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {
  private final UserRepository users;
  private final CustomerProfileRepository customers;
  private final DoctorProfileRepository doctors;
  private final AuditService audit;

  @Transactional
  public boolean updateCustomer(Long id, ProfileUpdateRequest form) {
    User user = users.findByIdForUpdate(id).orElseThrow();
    if (users.existsByPhoneAndIdNot(form.getPhone().trim(), id))
      throw new BusinessException("Số điện thoại đã được sử dụng.");
    boolean changed = !java.util.Objects.equals(user.getPhone(), form.getPhone().trim());
    user.setFullName(form.getFullName());
    user.setPhone(form.getPhone().trim());
    if (changed) {
      user.setPhoneVerified(false);
      user.setPhoneVerifiedAt(null);
    }
    CustomerProfile profile = customers.findByUser_Id(id).orElseGet(CustomerProfile::new);
    profile.setUser(user);
    profile.setGender(form.getGender());
    profile.setDateOfBirth(form.getDateOfBirth());
    profile.setAddress(form.getAddress());
    customers.save(profile);
    audit.record("PROFILE_UPDATED", "User", id, null);
    return changed;
  }

  @Transactional
  public void updateDoctor(Long id, DoctorProfileUpdateRequest form) {
    DoctorProfile existing = doctors.findByUser_Id(id).orElseThrow();
    var doctor = doctors.findByIdForUpdate(existing.getId()).orElseThrow();
    User user = users.findByIdForUpdate(id).orElseThrow();
    if (users.existsByPhoneAndIdNot(form.getPhone().trim(), id))
      throw new BusinessException("Số điện thoại đã được sử dụng.");
    user.setFullName(form.getFullName().trim());
    user.setPhone(form.getPhone().trim());
    doctor.setSpecialization(form.getSpecialization().trim());
    doctor.setYearsOfExperience(form.getYearsOfExperience());
    doctor.setBio(form.getBio());
    doctor.setAcceptingAppointments(form.isAcceptingAppointments());
    audit.record("DOCTOR_PROFILE_UPDATED", "DoctorProfile", doctor.getId(), null);
  }
}
