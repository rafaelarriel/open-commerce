package com.opencommerce.catalog.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.opencommerce.catalog.entities.Attribute;
import com.opencommerce.catalog.entities.AttributeOption;
import jakarta.validation.constraints.*;
import java.time.Instant;

public final class AttributeDtos {
  private AttributeDtos() {}

  public record DefinitionRequest(
      @NotBlank @Size(max = 100) String code,
      @NotBlank @Size(max = 255) String name,
      @Size(max = 2000) String description,
      @NotNull Attribute.Kind kind) {}

  public record DefinitionResponse(
      Long id,
      String code,
      String name,
      String description,
      Attribute.Kind kind,
      boolean active,
      Instant createdAt,
      Instant updatedAt) {
    public static DefinitionResponse from(Attribute a) {
      return new DefinitionResponse(
          a.getId(),
          a.getCode(),
          a.getName(),
          a.getDescription(),
          a.getKind(),
          a.isActive(),
          a.getCreatedAt(),
          a.getUpdatedAt());
    }
  }

  public record OptionRequest(
      @NotBlank @Size(max = 255) String label,
      @NotBlank @Size(max = 255) String value,
      @NotNull Integer position) {}

  public record OptionResponse(
      Long id,
      Long attributeId,
      String label,
      String value,
      Integer position,
      boolean active,
      Instant createdAt,
      Instant updatedAt) {
    public static OptionResponse from(AttributeOption o) {
      return new OptionResponse(
          o.getId(),
          o.getAttributeId(),
          o.getLabel(),
          o.getValue(),
          o.getPosition(),
          o.isActive(),
          o.getCreatedAt(),
          o.getUpdatedAt());
    }
  }

  public record AssignmentRequest(@NotNull JsonNode value) {}

  public record AssignmentResponse(
      Long id, Long attributeId, Object value, Instant createdAt, Instant updatedAt) {}
}
