package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.Getter;

@Entity
@Getter
@Table(name = "item_attributes")
public class ItemAttribute {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "item_attribute_seq")
  @SequenceGenerator(
      name = "item_attribute_seq",
      sequenceName = "item_attributes_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(nullable = false, updatable = false)
  private Long itemId;

  @Column(nullable = false, updatable = false)
  private Long attributeId;

  @Column(length = 2000)
  private String textValue;

  private Long integerValue;

  @Column(precision = 19, scale = 6)
  private BigDecimal decimalValue;

  private Boolean booleanValue;
  private LocalDate dateValue;
  private LocalDateTime dateTimeValue;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected ItemAttribute() {}

  public ItemAttribute(Long itemId, Long attributeId) {
    this.itemId = itemId;
    this.attributeId = attributeId;
  }

  public void clear() {
    textValue = null;
    integerValue = null;
    decimalValue = null;
    booleanValue = null;
    dateValue = null;
    dateTimeValue = null;
  }

  public void setTextValue(String v) {
    textValue = v;
  }

  public void setIntegerValue(Long v) {
    integerValue = v;
  }

  public void setDecimalValue(BigDecimal v) {
    decimalValue = v;
  }

  public void setBooleanValue(Boolean v) {
    booleanValue = v;
  }

  public void setDateValue(LocalDate v) {
    dateValue = v;
  }

  public void setDateTimeValue(LocalDateTime v) {
    dateTimeValue = v;
  }

  public void markUpdated() {
    updatedAt = Instant.now();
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
