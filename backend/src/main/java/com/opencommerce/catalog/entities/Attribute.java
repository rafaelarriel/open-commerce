package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;

@Entity
@Getter
@Table(name = "attributes")
public class Attribute {
  public enum Kind {
    TEXT,
    INTEGER,
    DECIMAL,
    BOOLEAN,
    DATE,
    DATETIME,
    SELECT,
    MULTI_SELECT
  }

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "attribute_seq")
  @SequenceGenerator(name = "attribute_seq", sequenceName = "attributes_id_seq", allocationSize = 1)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String code;

  @Column(nullable = false)
  private String name;

  @Column(length = 2000)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private Kind kind;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected Attribute() {}

  public Attribute(String code, String name, String description, Kind kind) {
    change(code, name, description, kind);
  }

  public void change(String code, String name, String description, Kind kind) {
    this.code = code;
    this.name = name;
    this.description = description;
    this.kind = kind;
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
