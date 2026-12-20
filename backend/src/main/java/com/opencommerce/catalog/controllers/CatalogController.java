package com.opencommerce.catalog.controllers;

import com.opencommerce.catalog.dto.CatalogDtos.*;
import com.opencommerce.catalog.entities.Item;
import com.opencommerce.catalog.services.CatalogService;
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
public class CatalogController {
  private final CatalogService catalog;

  public CatalogController(CatalogService catalog) {
    this.catalog = catalog;
  }

  private Pageable page(int number, int size, String sort, Set<String> allowed) {
    if (number < 0 || size < 1 || size > 100)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination");
    String[] parts = sort.split(",", -1);
    if (parts.length > 2
        || !allowed.contains(parts[0])
        || (parts.length == 2
            && !parts[1].equalsIgnoreCase("asc")
            && !parts[1].equalsIgnoreCase("desc")))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort");
    Sort.Direction direction =
        parts.length == 2 ? Sort.Direction.fromString(parts[1]) : Sort.Direction.ASC;
    Sort order = Sort.by(direction, parts[0]);
    if (!parts[0].equals("id")) order = order.and(Sort.by("id"));
    return PageRequest.of(number, size, order);
  }

  @PostMapping("/items")
  public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody ItemRequest request) {
    var result = catalog.createItem(request);
    return ResponseEntity.created(URI.create("/api/v1/catalog/items/" + result.id())).body(result);
  }

  @GetMapping("/items/{id}")
  public ItemDetail getItem(@PathVariable Long id) {
    return catalog.getItem(id);
  }

  @GetMapping("/items")
  public PagedModel<ItemResponse> listItems(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) Item.Kind kind,
      @RequestParam(required = false) Boolean active,
      @RequestParam(required = false) Long manufacturerId,
      @RequestParam(required = false) Long unitOfMeasureId,
      @RequestParam(required = false) Long supplierId,
      @RequestParam(required = false) List<String> attributeFilter,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,asc") String sort) {
    return new PagedModel<>(
        catalog.listItems(
            search,
            kind,
            active,
            manufacturerId,
            unitOfMeasureId,
            supplierId,
            attributeFilter,
            page(
                page,
                size,
                sort,
                Set.of(
                    "id",
                    "code",
                    "name",
                    "sku",
                    "barcode",
                    "kind",
                    "active",
                    "createdAt",
                    "updatedAt"))));
  }

  @PutMapping("/items/{id}")
  public ItemResponse updateItem(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
    return catalog.updateItem(id, request);
  }

  @PatchMapping("/items/{id}/status")
  public ItemResponse itemStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
    return catalog.itemStatus(id, request.active());
  }

  @PostMapping("/units-of-measure")
  public ResponseEntity<UnitResponse> createUnit(@Valid @RequestBody UnitRequest request) {
    var result = catalog.createUnit(request);
    return ResponseEntity.created(URI.create("/api/v1/catalog/units-of-measure/" + result.id()))
        .body(result);
  }

  @GetMapping("/units-of-measure/{id}")
  public UnitResponse getUnit(@PathVariable Long id) {
    return catalog.getUnit(id);
  }

  @GetMapping("/units-of-measure")
  public PagedModel<UnitResponse> listUnits(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) Boolean active,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,asc") String sort) {
    return new PagedModel<>(
        catalog.listUnits(
            search,
            active,
            page(
                page,
                size,
                sort,
                Set.of("id", "code", "name", "active", "createdAt", "updatedAt"))));
  }

  @PutMapping("/units-of-measure/{id}")
  public UnitResponse updateUnit(@PathVariable Long id, @Valid @RequestBody UnitRequest request) {
    return catalog.updateUnit(id, request);
  }

  @PatchMapping("/units-of-measure/{id}/status")
  public UnitResponse unitStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
    return catalog.unitStatus(id, request.active());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail integrity() {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.CONFLICT, "A value conflicts with an existing record or reference.");
  }
}
