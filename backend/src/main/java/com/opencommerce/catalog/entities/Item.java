package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;

@Entity
@Getter
@Table(name = "items")
public class Item {
  public enum Kind {
    PRODUCT,
    SERVICE
  }

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "item_id_generator")
  @SequenceGenerator(name = "item_id_generator", sequenceName = "items_id_seq", allocationSize = 1)
  private Long id;

  @Column(nullable = false, unique = true, updatable = false)
  private Long code;

  @Column(nullable = false)
  private String name;

  @Column(length = 2000)
  private String description;

  @Column(unique = true)
  private String sku;

  @Column(unique = true)
  private String barcode;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private Kind kind;

  private Long manufacturerId;

  @Column(nullable = false)
  private Long unitOfMeasureId;

  @Column(precision = 19, scale = 2)
  private BigDecimal salePrice;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected Item() {}

  public Item(Long code) {
    this.code = code;
  }

  public void change(
      String name,
      String description,
      String sku,
      String barcode,
      Kind kind,
      Long manufacturerId,
      Long unitOfMeasureId,
      BigDecimal salePrice) {
    this.name = name;
    this.description = description;
    this.sku = sku;
    this.barcode = barcode;
    this.kind = kind;
    this.manufacturerId = manufacturerId;
    this.unitOfMeasureId = unitOfMeasureId;
    this.salePrice = salePrice;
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
