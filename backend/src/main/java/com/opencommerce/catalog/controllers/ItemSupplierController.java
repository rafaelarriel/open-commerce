package com.opencommerce.catalog.controllers;

import com.opencommerce.catalog.dto.CatalogDtos.StatusRequest;
import com.opencommerce.catalog.dto.ItemSupplierDtos.*;
import com.opencommerce.catalog.services.ItemSupplierService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.web.PagedModel;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/catalog/items/{itemId}/suppliers")
public class ItemSupplierController {
  private final ItemSupplierService service;

  public ItemSupplierController(ItemSupplierService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<Response> create(
      @PathVariable Long itemId, @Valid @RequestBody CreateRequest request) {
    Response result = service.create(itemId, request);
    return ResponseEntity.created(
            URI.create("/api/v1/catalog/items/" + itemId + "/suppliers/" + result.supplierId()))
        .body(result);
  }

  @GetMapping("/{supplierId}")
  public Response get(@PathVariable Long itemId, @PathVariable Long supplierId) {
    return service.get(itemId, supplierId);
  }

  @GetMapping
  public PagedModel<Response> list(
      @PathVariable Long itemId,
      @RequestParam(required = false) Boolean active,
      @RequestParam(required = false) Boolean preferred,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,asc") String sort) {
    String[] p = sort.split(",", -1);
    if (page < 0
        || size < 1
        || size > 100
        || p.length > 2
        || !Set.of(
                "id",
                "supplierId",
                "supplierSku",
                "purchasePrice",
                "active",
                "preferred",
                "createdAt",
                "updatedAt")
            .contains(p[0])
        || (p.length == 2 && !p[1].equalsIgnoreCase("asc") && !p[1].equalsIgnoreCase("desc")))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination or sort");
    Sort order =
        Sort.by(p.length == 2 ? Sort.Direction.fromString(p[1]) : Sort.Direction.ASC, p[0]);
    if (!p[0].equals("id")) order = order.and(Sort.by("id"));
    return new PagedModel<>(
        service.list(itemId, active, preferred, search, PageRequest.of(page, size, order)));
  }

  @PutMapping("/{supplierId}")
  public Response update(
      @PathVariable Long itemId,
      @PathVariable Long supplierId,
      @Valid @RequestBody UpdateRequest request) {
    return service.update(itemId, supplierId, request);
  }

  @PatchMapping("/{supplierId}/status")
  public Response status(
      @PathVariable Long itemId,
      @PathVariable Long supplierId,
      @Valid @RequestBody StatusRequest request) {
    return service.status(itemId, supplierId, request.active());
  }

  @PatchMapping("/{supplierId}/preferred")
  public Response preferred(
      @PathVariable Long itemId,
      @PathVariable Long supplierId,
      @Valid @RequestBody PreferredRequest request) {
    return service.setPreferred(itemId, supplierId, request.preferred());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail integrity() {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.CONFLICT, "A value conflicts with an existing record or reference.");
  }
}
