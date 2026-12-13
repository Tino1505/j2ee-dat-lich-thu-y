package com.cuncung.billing.domain;

import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "expense_categories")
@Getter
@Setter
@NoArgsConstructor
public class ExpenseCategory extends BaseEntity {

  @Nationalized
  @Column(name = "name", nullable = false, unique = true, length = 100)
  private String name;

  @Nationalized
  @Column(name = "description", length = 500)
  private String description;

  @Column(name = "active", nullable = false)
  private boolean active = true;
}
