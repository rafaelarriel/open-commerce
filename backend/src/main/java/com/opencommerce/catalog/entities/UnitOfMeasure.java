package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;

@Entity
@Getter
@Table(name = "units_of_measure")
public class UnitOfMeasure {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "unit_id_generator")
  @SequenceGenerator(
      name = "unit_id_generator",
      sequenceName = "units_of_measure_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(nullable = false, unique = true, length = 32)
  private String code;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private boolean allowsFraction;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected UnitOfMeasure() {}

  public UnitOfMeasure(String code, String name, boolean allowsFraction) {
    change(code, name, allowsFraction);
  }

  public void change(String code, String name, boolean allowsFraction) {
    this.code = code;
    this.name = name;
    this.allowsFraction = allowsFraction;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  @PrePersist
  void create() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  void touch() {
    updatedAt = Instant.now();
  }
}
