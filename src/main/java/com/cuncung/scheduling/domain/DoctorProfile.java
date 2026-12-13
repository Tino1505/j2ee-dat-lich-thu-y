package com.cuncung.scheduling.domain;

import com.cuncung.identity.domain.User;
import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "doctor_profiles")
@Getter
@Setter
@NoArgsConstructor
public class DoctorProfile extends BaseEntity {

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false, unique = true)
  private User user;

  @Nationalized
  @Column(name = "specialization", nullable = false, length = 100)
  private String specialization;

  @Column(name = "license_number", nullable = false, unique = true, length = 50)
  private String licenseNumber;

  @Column(name = "years_of_experience", nullable = false)
  private Integer yearsOfExperience = 0;

  @Nationalized
  @Column(name = "bio", length = 1000)
  private String bio;

  @Column(name = "accepting_appointments", nullable = false)
  private boolean acceptingAppointments = true;
}
