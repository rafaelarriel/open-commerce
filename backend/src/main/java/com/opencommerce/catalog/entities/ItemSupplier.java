package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;

@Entity
@Getter
@Table(name = "item_suppliers")
public class ItemSupplier {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "item_supplier_generator")
  @SequenceGenerator(
      name = "item_supplier_generator",
      sequenceName = "item_suppliers_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(nullable = false, updatable = false)
  private Long itemId;

  @Column(nullable = false, updatable = false)
  private Long supplierId;

  private String supplierSku;

  @Column(precision = 19, scale = 2)
  private BigDecimal purchasePrice;

  @Column(nullable = false)
  private boolean preferred;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected ItemSupplier() {}

  public ItemSupplier(Long itemId, Long supplierId) {
    this.itemId = itemId;
    this.supplierId = supplierId;
  }

  public void change(String sku, BigDecimal price) {
    supplierSku = sku == null || sku.isBlank() ? null : sku.trim();
    purchasePrice = price;
  }

  public void setPreferred(boolean preferred) {
    this.preferred = preferred;
  }

  public void setActive(boolean active) {
    this.active = active;
    if (!active) preferred = false;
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
