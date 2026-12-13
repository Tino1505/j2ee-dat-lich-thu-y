package com.cuncung.identity.domain;

import com.cuncung.customer.domain.CustomerProfile;
import com.cuncung.platform.domain.BaseEntity;
import com.cuncung.scheduling.domain.DoctorProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {
  @jakarta.persistence.Version
  @Column(name = "version", nullable = false)
  private long version;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "role_id", nullable = false)
  private Role role;

  @Column(name = "email", nullable = false, unique = true, length = 150)
  private String email;

  @Column(name = "password_hash", nullable = false, length = 100)
  private String passwordHash;

  @Nationalized
  @Column(name = "full_name", length = 100)
  private String fullName;

  @Column(name = "phone", length = 15, unique = true)
  private String phone;

  @Column(name = "phone_verified", nullable = false)
  private boolean phoneVerified = false;

  @Column(name = "phone_verified_at")
  private LocalDateTime phoneVerifiedAt;

  @Column(name = "avatar_url", length = 255)
  private String avatarUrl;

  @Column(name = "enabled", nullable = false)
  private boolean enabled = true;

  @Column(name = "last_login_at")
  private LocalDateTime lastLoginAt;

  @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
  private CustomerProfile customerProfile;

  @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
  private DoctorProfile doctorProfile;
}
