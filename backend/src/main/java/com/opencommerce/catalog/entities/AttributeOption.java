package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;

@Entity
@Getter
@Table(name = "attribute_options")
public class AttributeOption {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "option_seq")
  @SequenceGenerator(
      name = "option_seq",
      sequenceName = "attribute_options_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(nullable = false, updatable = false)
  private Long attributeId;

  @Column(nullable = false)
  private String label;

  @Column(name = "option_value", nullable = false)
  private String value;

  @Column(name = "sort_position", nullable = false)
  private Integer position;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected AttributeOption() {}

  public AttributeOption(Long attributeId, String label, String value, int position) {
    this.attributeId = attributeId;
    change(label, value, position);
  }

  public void change(String label, String value, int position) {
    this.label = label;
    this.value = value;
    this.position = position;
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
