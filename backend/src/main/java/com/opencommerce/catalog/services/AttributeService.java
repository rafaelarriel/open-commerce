package com.opencommerce.catalog.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.opencommerce.catalog.dto.AttributeDtos.*;
import com.opencommerce.catalog.entities.Attribute;
import com.opencommerce.catalog.entities.AttributeOption;
import com.opencommerce.catalog.entities.ItemAttribute;
import com.opencommerce.catalog.entities.ItemAttributeOption;
import com.opencommerce.catalog.repositories.*;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AttributeService {
  private final AttributeRepository attributes;
  private final AttributeOptionRepository options;
  private final ItemAttributeRepository values;
  private final ItemAttributeOptionRepository selections;
  private final ItemRepository items;

  public AttributeService(
      AttributeRepository attributes,
      AttributeOptionRepository options,
      ItemAttributeRepository values,
      ItemAttributeOptionRepository selections,
      ItemRepository items) {
    this.attributes = attributes;
    this.options = options;
    this.values = values;
    this.selections = selections;
    this.items = items;
  }

  private ResponseStatusException bad(String message) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
  }

  private ResponseStatusException missing(String message) {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
  }

  private Attribute attribute(Long id) {
    return attributes.findById(id).orElseThrow(() -> missing("Attribute not found"));
  }

  private Attribute lock(Long id) {
    return attributes.lock(id).orElseThrow(() -> missing("Attribute not found"));
  }

  private AttributeOption option(Long attributeId, Long id) {
    return options
        .findByIdAndAttributeId(id, attributeId)
        .orElseThrow(() -> missing("Option not found"));
  }

  private void item(Long id) {
    if (!items.existsById(id)) throw missing("Item not found");
  }

  private static String nullable(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private static boolean selectable(Attribute.Kind k) {
    return k == Attribute.Kind.SELECT || k == Attribute.Kind.MULTI_SELECT;
  }

  public DefinitionResponse create(DefinitionRequest r) {
    return DefinitionResponse.from(
        attributes.saveAndFlush(
            new Attribute(
                r.code().trim().toUpperCase(Locale.ROOT),
                r.name().trim(),
                nullable(r.description()),
                r.kind())));
  }

  public DefinitionResponse update(Long id, DefinitionRequest r) {
    Attribute a = lock(id);
    if (a.getKind() != r.kind()
        && (values.existsByAttributeId(id) || options.existsByAttributeId(id)))
      throw bad("Attribute kind cannot change while values or options exist");
    a.change(
        r.code().trim().toUpperCase(Locale.ROOT),
        r.name().trim(),
        nullable(r.description()),
        r.kind());
    return DefinitionResponse.from(attributes.saveAndFlush(a));
  }

  public DefinitionResponse status(Long id, boolean active) {
    Attribute a = lock(id);
    a.setActive(active);
    return DefinitionResponse.from(attributes.saveAndFlush(a));
  }

  @Transactional(readOnly = true)
  public DefinitionResponse get(Long id) {
    return DefinitionResponse.from(attribute(id));
  }

  @Transactional(readOnly = true)
  public Page<DefinitionResponse> list(
      String search, Attribute.Kind kind, Boolean active, Pageable pageable) {
    Specification<Attribute> spec =
        (root, q, cb) -> {
          List<Predicate> p = new ArrayList<>();
          if (search != null && !search.isBlank()) {
            String s = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            p.add(
                cb.or(
                    cb.like(cb.lower(root.get("name")), s),
                    cb.like(cb.lower(root.get("code")), s)));
          }
          if (kind != null) p.add(cb.equal(root.get("kind"), kind));
          if (active != null) p.add(cb.equal(root.get("active"), active));
          return cb.and(p.toArray(Predicate[]::new));
        };
    return attributes.findAll(spec, pageable).map(DefinitionResponse::from);
  }

  public OptionResponse createOption(Long attributeId, OptionRequest r) {
    Attribute a = lock(attributeId);
    if (!selectable(a.getKind())) throw bad("Only selection attributes can have options");
    return OptionResponse.from(
        options.saveAndFlush(
            new AttributeOption(attributeId, r.label().trim(), r.value().trim(), r.position())));
  }

  public OptionResponse updateOption(Long attributeId, Long id, OptionRequest r) {
    lock(attributeId);
    AttributeOption o = option(attributeId, id);
    o.change(r.label().trim(), r.value().trim(), r.position());
    return OptionResponse.from(options.saveAndFlush(o));
  }

  public OptionResponse optionStatus(Long attributeId, Long id, boolean active) {
    lock(attributeId);
    AttributeOption o = option(attributeId, id);
    o.setActive(active);
    return OptionResponse.from(options.saveAndFlush(o));
  }

  @Transactional(readOnly = true)
  public OptionResponse getOption(Long attributeId, Long id) {
    attribute(attributeId);
    return OptionResponse.from(option(attributeId, id));
  }

  @Transactional(readOnly = true)
  public List<OptionResponse> listOptions(Long attributeId) {
    attribute(attributeId);
    return options.findByAttributeIdOrderByPositionAscIdAsc(attributeId).stream()
        .map(OptionResponse::from)
        .toList();
  }

  public AssignmentResponse put(Long itemId, Long attributeId, JsonNode value) {
    item(itemId);
    Attribute a = lock(attributeId);
    Optional<ItemAttribute> existing = values.findByItemIdAndAttributeId(itemId, attributeId);
    if (existing.isEmpty() && !a.isActive()) throw bad("Attribute is inactive");
    if (value == null || value.isNull()) throw bad("Value is required");
    ItemAttribute assignment = existing.orElseGet(() -> new ItemAttribute(itemId, attributeId));
    Set<Long> previous = new HashSet<>();
    if (assignment.getId() != null)
      selections
          .findByItemAttributeIdOrderByAttributeOptionIdAsc(assignment.getId())
          .forEach(s -> previous.add(s.getAttributeOptionId()));
    List<Long> chosen = new ArrayList<>();
    assignment.clear();
    try {
      switch (a.getKind()) {
        case TEXT -> {
          if (!value.isTextual() || value.textValue().length() > 2000) throw bad("Expected text");
          assignment.setTextValue(value.textValue());
        }
        case INTEGER -> {
          if (!value.isIntegralNumber() || !value.canConvertToLong()) throw bad("Expected integer");
          assignment.setIntegerValue(value.longValue());
        }
        case DECIMAL -> {
          if (!value.isNumber()) throw bad("Expected decimal");
          BigDecimal decimal = value.decimalValue();
          if (decimal.scale() > 6 || decimal.precision() - decimal.scale() > 13)
            throw bad("Decimal exceeds precision");
          assignment.setDecimalValue(decimal);
        }
        case BOOLEAN -> {
          if (!value.isBoolean()) throw bad("Expected boolean");
          assignment.setBooleanValue(value.booleanValue());
        }
        case DATE -> {
          if (!value.isTextual()) throw bad("Expected ISO date");
          assignment.setDateValue(LocalDate.parse(value.textValue()));
        }
        case DATETIME -> {
          if (!value.isTextual()) throw bad("Expected ISO local datetime");
          assignment.setDateTimeValue(LocalDateTime.parse(value.textValue()));
        }
        case SELECT -> {
          if (!value.isIntegralNumber() || !value.canConvertToLong())
            throw bad("Expected option ID");
          chosen.add(value.longValue());
        }
        case MULTI_SELECT -> {
          if (!value.isArray() || value.isEmpty()) throw bad("Expected nonempty option IDs");
          for (JsonNode v : value) {
            if (!v.isIntegralNumber() || !v.canConvertToLong()) throw bad("Expected option ID");
            chosen.add(v.longValue());
          }
          if (new HashSet<>(chosen).size() != chosen.size()) throw bad("Duplicate option");
        }
      }
    } catch (DateTimeParseException e) {
      throw bad("Invalid date or datetime");
    }
    for (Long optionId : chosen) {
      AttributeOption o =
          options
              .findByIdAndAttributeId(optionId, attributeId)
              .orElseThrow(() -> bad("Option does not belong to attribute"));
      if (!o.isActive() && !previous.contains(optionId)) throw bad("Option is inactive");
    }
    assignment.markUpdated();
    assignment = values.saveAndFlush(assignment);
    selections.deleteByItemAttributeId(assignment.getId());
    selections.flush();
    for (Long optionId : chosen)
      selections.save(new ItemAttributeOption(assignment.getId(), optionId, attributeId));
    selections.flush();
    return response(assignment, a, chosen);
  }

  private AssignmentResponse response(ItemAttribute v, Attribute a, List<Long> chosen) {
    Object result =
        switch (a.getKind()) {
          case TEXT -> v.getTextValue();
          case INTEGER -> v.getIntegerValue();
          case DECIMAL -> v.getDecimalValue();
          case BOOLEAN -> v.getBooleanValue();
          case DATE -> v.getDateValue();
          case DATETIME -> v.getDateTimeValue();
          case SELECT -> chosen.getFirst();
          case MULTI_SELECT -> chosen;
        };
    return new AssignmentResponse(
        v.getId(), v.getAttributeId(), result, v.getCreatedAt(), v.getUpdatedAt());
  }

  @Transactional(readOnly = true)
  public List<AssignmentResponse> listAssignments(Long itemId) {
    item(itemId);
    List<ItemAttribute> assignments = values.findByItemIdOrderByAttributeIdAsc(itemId);
    if (assignments.isEmpty()) return List.of();
    Map<Long, Attribute> definitions = new HashMap<>();
    attributes
        .findAllById(assignments.stream().map(ItemAttribute::getAttributeId).toList())
        .forEach(a -> definitions.put(a.getId(), a));
    Map<Long, List<Long>> selected = new HashMap<>();
    selections
        .findByItemAttributeIdInOrderByAttributeOptionIdAsc(
            assignments.stream().map(ItemAttribute::getId).toList())
        .forEach(
            s ->
                selected
                    .computeIfAbsent(s.getItemAttributeId(), ignored -> new ArrayList<>())
                    .add(s.getAttributeOptionId()));
    return assignments.stream()
        .map(
            v ->
                response(
                    v,
                    definitions.get(v.getAttributeId()),
                    selected.getOrDefault(v.getId(), List.of())))
        .toList();
  }

  public void remove(Long itemId, Long attributeId) {
    item(itemId);
    lock(attributeId);
    ItemAttribute v =
        values
            .findByItemIdAndAttributeId(itemId, attributeId)
            .orElseThrow(() -> missing("Assignment not found"));
    selections.deleteByItemAttributeId(v.getId());
    selections.flush();
    values.delete(v);
  }
}
