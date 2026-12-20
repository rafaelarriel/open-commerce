package com.opencommerce.catalog.services;

import com.opencommerce.catalog.dto.ItemSupplierDtos.*;
import com.opencommerce.catalog.entities.ItemSupplier;
import com.opencommerce.catalog.repositories.ItemRepository;
import com.opencommerce.catalog.repositories.ItemSupplierRepository;
import com.opencommerce.partner.PartnerApi;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ItemSupplierService {
  private final ItemRepository items;
  private final ItemSupplierRepository suppliers;
  private final PartnerApi partners;

  public ItemSupplierService(
      ItemRepository items, ItemSupplierRepository suppliers, PartnerApi partners) {
    this.items = items;
    this.suppliers = suppliers;
    this.partners = partners;
  }

  private void lock(Long itemId) {
    items
        .lock(itemId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
  }

  private void exists(Long itemId) {
    if (!items.existsById(itemId))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
  }

  private void eligible(Long supplierId) {
    if (!partners.isActiveSupplier(supplierId))
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Supplier must be active and have the SUPPLIER role");
  }

  private ItemSupplier relation(Long itemId, Long supplierId) {
    return suppliers
        .findByItemIdAndSupplierId(itemId, supplierId)
        .orElseThrow(
            () ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Supplier relationship not found"));
  }

  private void preferred(ItemSupplier target, boolean preferred) {
    if (preferred) {
      if (!target.isActive())
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Inactive relationship cannot be preferred");
      eligible(target.getSupplierId());
      suppliers
          .findByItemIdAndPreferredTrue(target.getItemId())
          .ifPresent(
              previous -> {
                if (!previous.getSupplierId().equals(target.getSupplierId()))
                  previous.setPreferred(false);
              });
    }
    target.setPreferred(preferred);
  }

  public Response create(Long itemId, CreateRequest request) {
    lock(itemId);
    eligible(request.supplierId());
    if (suppliers.findByItemIdAndSupplierId(itemId, request.supplierId()).isPresent())
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Supplier relationship already exists");
    ItemSupplier s = new ItemSupplier(itemId, request.supplierId());
    s.change(request.supplierSku(), request.purchasePrice());
    if (Boolean.TRUE.equals(request.preferred())) preferred(s, true);
    return Response.from(suppliers.saveAndFlush(s));
  }

  public Response update(Long itemId, Long supplierId, UpdateRequest request) {
    lock(itemId);
    ItemSupplier s = relation(itemId, supplierId);
    s.change(request.supplierSku(), request.purchasePrice());
    return Response.from(suppliers.saveAndFlush(s));
  }

  public Response status(Long itemId, Long supplierId, boolean active) {
    lock(itemId);
    ItemSupplier s = relation(itemId, supplierId);
    if (active && !s.isActive()) eligible(supplierId);
    s.setActive(active);
    return Response.from(suppliers.saveAndFlush(s));
  }

  public Response setPreferred(Long itemId, Long supplierId, boolean flag) {
    lock(itemId);
    ItemSupplier s = relation(itemId, supplierId);
    preferred(s, flag);
    return Response.from(suppliers.saveAndFlush(s));
  }

  @Transactional(readOnly = true)
  public Response get(Long itemId, Long supplierId) {
    exists(itemId);
    return Response.from(relation(itemId, supplierId));
  }

  @Transactional(readOnly = true)
  public Page<Response> list(
      Long itemId, Boolean active, Boolean preferred, String search, Pageable page) {
    exists(itemId);
    Specification<ItemSupplier> spec =
        (root, query, cb) -> {
          List<Predicate> p = new ArrayList<>();
          p.add(cb.equal(root.get("itemId"), itemId));
          if (active != null) p.add(cb.equal(root.get("active"), active));
          if (preferred != null) p.add(cb.equal(root.get("preferred"), preferred));
          if (search != null && !search.isBlank())
            p.add(
                cb.like(
                    cb.lower(root.get("supplierSku")),
                    "%" + search.trim().toLowerCase(Locale.ROOT) + "%"));
          return cb.and(p.toArray(Predicate[]::new));
        };
    return suppliers.findAll(spec, page).map(Response::from);
  }
}
