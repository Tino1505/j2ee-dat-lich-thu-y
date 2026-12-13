package com.cuncung.scheduling.domain;

import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "service_resources")
@Getter
@Setter
@NoArgsConstructor
public class ServiceResource extends BaseEntity {

  @Column(name = "code", nullable = false, unique = true, length = 30)
  private String code;

  @Nationalized
  @Column(name = "name", nullable = false, length = 100)
  private String name;

  @Column(name = "capacity", nullable = false)
  private Integer capacity;

  @Column(name = "open_time", nullable = false)
  private LocalTime openTime;

  @Column(name = "close_time", nullable = false)
  private LocalTime closeTime;

  @Column(name = "active", nullable = false)
  private boolean active = true;
}
