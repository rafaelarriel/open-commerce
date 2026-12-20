package com.opencommerce.catalog.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.opencommerce.catalog.dto.ItemSupplierDtos.CreateRequest;
import com.opencommerce.catalog.entities.Item;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class CatalogDtos {
  private CatalogDtos() {}

  public record ItemRequest(
      @NotBlank @Size(max = 255) String name,
      @Size(max = 2000) String description,
      @Size(max = 255) String sku,
      @Size(max = 255) String barcode,
      Item.Kind kind,
      Long manufacturerId,
      Long unitOfMeasureId,
      @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal salePrice,
      List<@Valid InitialAttribute> attributes,
      List<@NotNull @Valid CreateRequest> suppliers) {}

  public record InitialAttribute(@NotNull Long attributeId, @NotNull JsonNode value) {}

  public record ItemResponse(
      Long id,
      Long code,
      String name,
      String description,
      String sku,
      String barcode,
      Item.Kind kind,
      Long manufacturerId,
      Long unitOfMeasureId,
      BigDecimal salePrice,
      boolean active,
      Instant createdAt,
      Instant updatedAt) {
    public static ItemResponse from(Item i) {
      return new ItemResponse(
          i.getId(),
          i.getCode(),
          i.getName(),
          i.getDescription(),
          i.getSku(),
          i.getBarcode(),
          i.getKind(),
          i.getManufacturerId(),
          i.getUnitOfMeasureId(),
          i.getSalePrice(),
          i.isActive(),
          i.getCreatedAt(),
          i.getUpdatedAt());
    }
  }

  public record UnitRequest(
      @NotBlank @Size(max = 32) String code,
      @NotBlank @Size(max = 255) String name,
      @NotNull Boolean allowsFraction) {}

  public record UnitResponse(
      Long id,
      String code,
      String name,
      boolean allowsFraction,
      boolean active,
      Instant createdAt,
      Instant updatedAt) {
    public static UnitResponse from(com.opencommerce.catalog.entities.UnitOfMeasure u) {
      return new UnitResponse(
          u.getId(),
          u.getCode(),
          u.getName(),
          u.isAllowsFraction(),
          u.isActive(),
          u.getCreatedAt(),
          u.getUpdatedAt());
    }
  }

  public record StatusRequest(@NotNull Boolean active) {}

  public record ItemDetail(
      Long id,
      Long code,
      String name,
      String description,
      String sku,
      String barcode,
      Item.Kind kind,
      Long manufacturerId,
      Long unitOfMeasureId,
      BigDecimal salePrice,
      boolean active,
      Instant createdAt,
      Instant updatedAt,
      List<AttributeDtos.AssignmentResponse> attributes) {
    public static ItemDetail from(Item i, List<AttributeDtos.AssignmentResponse> attributes) {
      return new ItemDetail(
          i.getId(),
          i.getCode(),
          i.getName(),
          i.getDescription(),
          i.getSku(),
          i.getBarcode(),
          i.getKind(),
          i.getManufacturerId(),
          i.getUnitOfMeasureId(),
          i.getSalePrice(),
          i.isActive(),
          i.getCreatedAt(),
          i.getUpdatedAt(),
          attributes);
    }
  }
}
