package com.opencommerce.catalog.dto;

import com.opencommerce.catalog.entities.ItemSupplier;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class ItemSupplierDtos {
  private ItemSupplierDtos() {}

  public record CreateRequest(
      @NotNull Long supplierId,
      @Size(max = 255) String supplierSku,
      @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal purchasePrice,
      Boolean preferred) {}

  public record UpdateRequest(
      @Size(max = 255) String supplierSku,
      @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal purchasePrice) {}

  public record PreferredRequest(@NotNull Boolean preferred) {}

  public record Response(
      Long id,
      Long itemId,
      Long supplierId,
      String supplierSku,
      BigDecimal purchasePrice,
      boolean preferred,
      boolean active,
      Instant createdAt,
      Instant updatedAt) {
    public static Response from(ItemSupplier s) {
      return new Response(
          s.getId(),
          s.getItemId(),
          s.getSupplierId(),
          s.getSupplierSku(),
          s.getPurchasePrice(),
          s.isPreferred(),
          s.isActive(),
          s.getCreatedAt(),
          s.getUpdatedAt());
    }
  }
}
