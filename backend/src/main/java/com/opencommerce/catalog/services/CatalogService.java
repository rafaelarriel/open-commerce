package com.opencommerce.catalog.services;

import com.opencommerce.catalog.dto.CatalogDtos.*;
import com.opencommerce.catalog.entities.*;
import com.opencommerce.catalog.repositories.*;
import com.opencommerce.partner.PartnerApi;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CatalogService {
  private final ItemRepository items;
  private final UnitRepository units;
  private final PartnerApi partners;
  private final JdbcTemplate jdbc;
  private final AttributeService attributes;
  private final AttributeFilters attributeFilters;
  private final ItemSupplierService itemSuppliers;

  public CatalogService(
      ItemRepository items,
      UnitRepository units,
      PartnerApi partners,
      JdbcTemplate jdbc,
      AttributeService attributes,
      AttributeFilters attributeFilters,
      ItemSupplierService itemSuppliers) {
    this.items = items;
    this.units = units;
    this.partners = partners;
    this.jdbc = jdbc;
    this.attributes = attributes;
    this.attributeFilters = attributeFilters;
    this.itemSuppliers = itemSuppliers;
  }

  private static String optional(String s) {
    return s == null || s.isBlank() ? null : s.trim();
  }

  private static ResponseStatusException bad(String message) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
  }

  private Item item(Long id) {
    return items
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
  }

  private UnitOfMeasure unit(Long id) {
    return units
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unit not found"));
  }

  private void updateItem(Item item, ItemRequest request) {
    Long manufacturer = request.manufacturerId();
    if (manufacturer != null
        && !Objects.equals(manufacturer, item.getManufacturerId())
        && !partners.isActiveManufacturer(manufacturer))
      throw bad("Manufacturer must be an active manufacturer partner");
    Long unitId = request.unitOfMeasureId();
    if (unitId == null)
      unitId =
          units
              .findByCode("UN")
              .orElseThrow(() -> new IllegalStateException("Default unit is missing"))
              .getId();
    UnitOfMeasure selected = units.findById(unitId).orElseThrow(() -> bad("Unit does not exist"));
    if (!selected.isActive() && !Objects.equals(unitId, item.getUnitOfMeasureId()))
      throw bad("Unit is inactive");
    item.change(
        request.name().trim(),
        optional(request.description()),
        optional(request.sku()),
        optional(request.barcode()),
        request.kind() == null ? Item.Kind.PRODUCT : request.kind(),
        manufacturer,
        unitId,
        request.salePrice());
  }

  public ItemResponse createItem(ItemRequest request) {
    if (request.suppliers() != null
        && request.suppliers().stream().filter(s -> Boolean.TRUE.equals(s.preferred())).count()
            > 1) {
      throw bad("Only one supplier can be preferred");
    }
    Item i = new Item(jdbc.queryForObject("select nextval('items_code_seq')", Long.class));
    updateItem(i, request);
    items.saveAndFlush(i);
    if (request.attributes() != null) {
      Set<Long> seen = new HashSet<>();
      for (InitialAttribute a : request.attributes()) {
        if (a == null || !seen.add(a.attributeId())) throw bad("Duplicate or invalid attribute");
        attributes.put(i.getId(), a.attributeId(), a.value());
      }
    }
    if (request.suppliers() != null) {
      for (var supplier : request.suppliers()) {
        itemSuppliers.create(i.getId(), supplier);
      }
    }
    return ItemResponse.from(i);
  }

  public ItemResponse updateItem(Long id, ItemRequest request) {
    Item i = item(id);
    updateItem(i, request);
    return ItemResponse.from(items.saveAndFlush(i));
  }

  public ItemResponse itemStatus(Long id, boolean active) {
    Item i = item(id);
    i.setActive(active);
    return ItemResponse.from(items.saveAndFlush(i));
  }

  @Transactional(readOnly = true)
  public ItemDetail getItem(Long id) {
    return ItemDetail.from(item(id), attributes.listAssignments(id));
  }

  @Transactional(readOnly = true)
  public Page<ItemResponse> listItems(
      String search,
      Item.Kind kind,
      Boolean active,
      Long manufacturerId,
      Long unitId,
      Long supplierId,
      List<String> filters,
      Pageable page) {
    Specification<Item> spec =
        (root, query, cb) -> {
          List<Predicate> p = new ArrayList<>();
          if (search != null && !search.isBlank()) {
            String term = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            p.add(
                cb.or(
                    cb.like(cb.lower(root.get("name")), term),
                    cb.like(cb.lower(root.get("sku")), term),
                    cb.like(cb.lower(root.get("barcode")), term),
                    cb.like(root.get("code").as(String.class), term)));
          }
          if (kind != null) p.add(cb.equal(root.get("kind"), kind));
          if (active != null) p.add(cb.equal(root.get("active"), active));
          if (manufacturerId != null) p.add(cb.equal(root.get("manufacturerId"), manufacturerId));
          if (unitId != null) p.add(cb.equal(root.get("unitOfMeasureId"), unitId));
          if (supplierId != null) {
            var subquery = query.subquery(Long.class);
            var relation = subquery.from(ItemSupplier.class);
            subquery
                .select(relation.get("id"))
                .where(
                    cb.equal(relation.get("itemId"), root.get("id")),
                    cb.equal(relation.get("supplierId"), supplierId),
                    cb.isTrue(relation.get("active")));
            p.add(cb.exists(subquery));
          }
          return cb.and(p.toArray(Predicate[]::new));
        };
    return items.findAll(spec.and(attributeFilters.build(filters)), page).map(ItemResponse::from);
  }

  private String code(String input) {
    return input.trim().toUpperCase(Locale.ROOT);
  }

  public UnitResponse createUnit(UnitRequest request) {
    return UnitResponse.from(
        units.saveAndFlush(
            new UnitOfMeasure(
                code(request.code()), request.name().trim(), request.allowsFraction())));
  }

  public UnitResponse updateUnit(Long id, UnitRequest request) {
    UnitOfMeasure u = unit(id);
    String nextCode = code(request.code());
    if (u.getCode().equals("UN") && !nextCode.equals("UN"))
      throw bad("Default unit code cannot be changed");
    u.change(nextCode, request.name().trim(), request.allowsFraction());
    return UnitResponse.from(units.saveAndFlush(u));
  }

  public UnitResponse unitStatus(Long id, boolean active) {
    UnitOfMeasure u = unit(id);
    if (!active && u.getCode().equals("UN")) throw bad("Default unit cannot be deactivated");
    u.setActive(active);
    return UnitResponse.from(units.saveAndFlush(u));
  }

  @Transactional(readOnly = true)
  public UnitResponse getUnit(Long id) {
    return UnitResponse.from(unit(id));
  }

  @Transactional(readOnly = true)
  public Page<UnitResponse> listUnits(String search, Boolean active, Pageable page) {
    Specification<UnitOfMeasure> spec =
        (root, query, cb) -> {
          List<Predicate> p = new ArrayList<>();
          if (search != null && !search.isBlank()) {
            String t = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            p.add(
                cb.or(
                    cb.like(cb.lower(root.get("name")), t),
                    cb.like(cb.lower(root.get("code")), t)));
          }
          if (active != null) p.add(cb.equal(root.get("active"), active));
          return cb.and(p.toArray(Predicate[]::new));
        };
    return units.findAll(spec, page).map(UnitResponse::from);
  }
}
