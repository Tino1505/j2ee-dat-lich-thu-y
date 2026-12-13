package com.cuncung.scheduling.domain;

import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
public class ServiceItem extends BaseEntity {

  @Column(name = "code", nullable = false, unique = true, length = 30)
  private String code;

  @Nationalized
  @Column(name = "name", nullable = false, length = 100)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(name = "service_type", nullable = false, length = 20)
  private ServiceType serviceType;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "resource_id")
  private ServiceResource resource;

  @Nationalized
  @Column(name = "description", length = 1000)
  private String description;

  @Column(name = "price", nullable = false, precision = 18, scale = 2)
  private BigDecimal price;

  @Column(name = "duration_minutes", nullable = false)
  private Integer durationMinutes;

  @Column(name = "image_url", length = 255)
  private String imageUrl;

  @Column(name = "active", nullable = false)
  private boolean active = true;
}
