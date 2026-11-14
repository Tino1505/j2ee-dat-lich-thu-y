package com.cuncung.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

/**
 * Bảng 9/23: service_resources – Khu vực phục vụ dịch vụ không cần bác sĩ (VD: GROOMING_AREA).
 * Dòng này bị khóa bi quan (PESSIMISTIC_WRITE) khi đặt lịch grooming để kiểm tra số chỗ (capacity).
 */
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

