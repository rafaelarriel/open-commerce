package com.opencommerce.catalog.controllers;

import com.opencommerce.catalog.dto.AttributeDtos.*;
import com.opencommerce.catalog.dto.CatalogDtos.StatusRequest;
import com.opencommerce.catalog.entities.Attribute;
import com.opencommerce.catalog.services.AttributeService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.web.PagedModel;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/catalog")
public class AttributeController {
  private final AttributeService attributes;

  public AttributeController(AttributeService attributes) {
    this.attributes = attributes;
  }

  @PostMapping("/attributes")
  public ResponseEntity<DefinitionResponse> create(@Valid @RequestBody DefinitionRequest r) {
    var a = attributes.create(r);
    return ResponseEntity.created(URI.create("/api/v1/catalog/attributes/" + a.id())).body(a);
  }

  @GetMapping("/attributes/{id}")
  public DefinitionResponse get(@PathVariable Long id) {
    return attributes.get(id);
  }

  @GetMapping("/attributes")
  public PagedModel<DefinitionResponse> list(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) Attribute.Kind kind,
      @RequestParam(required = false) Boolean active,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,asc") String sort) {
    String[] p = sort.split(",", -1);
    if (page < 0
        || size < 1
        || size > 100
        || p.length > 2
        || !Set.of("id", "code", "name", "kind", "active", "createdAt", "updatedAt").contains(p[0])
        || (p.length == 2 && !p[1].equalsIgnoreCase("asc") && !p[1].equalsIgnoreCase("desc")))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination or sort");
    Sort order =
        Sort.by(p.length == 2 ? Sort.Direction.fromString(p[1]) : Sort.Direction.ASC, p[0]);
    if (!p[0].equals("id")) order = order.and(Sort.by("id"));
    return new PagedModel<>(
        attributes.list(search, kind, active, PageRequest.of(page, size, order)));
  }

  @PutMapping("/attributes/{id}")
  public DefinitionResponse update(@PathVariable Long id, @Valid @RequestBody DefinitionRequest r) {
    return attributes.update(id, r);
  }

  @PatchMapping("/attributes/{id}/status")
  public DefinitionResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
    return attributes.status(id, r.active());
  }

  @PostMapping("/attributes/{attributeId}/options")
  public ResponseEntity<OptionResponse> createOption(
      @PathVariable Long attributeId, @Valid @RequestBody OptionRequest r) {
    var o = attributes.createOption(attributeId, r);
    return ResponseEntity.created(
            URI.create("/api/v1/catalog/attributes/" + attributeId + "/options/" + o.id()))
        .body(o);
  }

  @GetMapping("/attributes/{attributeId}/options")
  public List<OptionResponse> options(@PathVariable Long attributeId) {
    return attributes.listOptions(attributeId);
  }

  @GetMapping("/attributes/{attributeId}/options/{id}")
  public OptionResponse option(@PathVariable Long attributeId, @PathVariable Long id) {
    return attributes.getOption(attributeId, id);
  }

  @PutMapping("/attributes/{attributeId}/options/{id}")
  public OptionResponse updateOption(
      @PathVariable Long attributeId, @PathVariable Long id, @Valid @RequestBody OptionRequest r) {
    return attributes.updateOption(attributeId, id, r);
  }

  @PatchMapping("/attributes/{attributeId}/options/{id}/status")
  public OptionResponse optionStatus(
      @PathVariable Long attributeId, @PathVariable Long id, @Valid @RequestBody StatusRequest r) {
    return attributes.optionStatus(attributeId, id, r.active());
  }

  @GetMapping("/items/{itemId}/attributes")
  public List<AssignmentResponse> assignments(@PathVariable Long itemId) {
    return attributes.listAssignments(itemId);
  }

  @PutMapping("/items/{itemId}/attributes/{attributeId}")
  public AssignmentResponse put(
      @PathVariable Long itemId,
      @PathVariable Long attributeId,
      @Valid @RequestBody AssignmentRequest r) {
    return attributes.put(itemId, attributeId, r.value());
  }

  @DeleteMapping("/items/{itemId}/attributes/{attributeId}")
  public ResponseEntity<Void> remove(@PathVariable Long itemId, @PathVariable Long attributeId) {
    attributes.remove(itemId, attributeId);
    return ResponseEntity.noContent().build();
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail integrity() {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.CONFLICT, "A value conflicts with an existing record or reference.");
  }
}
