package com.opencommerce.catalog.services;

import com.opencommerce.catalog.entities.Attribute;
import com.opencommerce.catalog.entities.Item;
import com.opencommerce.catalog.entities.ItemAttribute;
import com.opencommerce.catalog.entities.ItemAttributeOption;
import jakarta.persistence.criteria.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AttributeFilters {
  private final AttributeService attributes;

  public AttributeFilters(AttributeService attributes) {
    this.attributes = attributes;
  }

  private record Filter(long id, Attribute.Kind kind, String operator, Object value) {}

  public Specification<Item> build(List<String> inputs) {
    if (inputs == null || inputs.isEmpty()) return (root, query, cb) -> cb.conjunction();
    List<Filter> filters = new ArrayList<>();
    for (String input : inputs) {
      String[] parts = input.split(":", 3);
      if (parts.length != 3 || parts[2].isBlank()) throw invalid();
      try {
        long id = Long.parseLong(parts[0]);
        Attribute.Kind kind = attributes.get(id).kind();
        String op = parts[1];
        Set<String> allowed =
            switch (kind) {
              case TEXT -> Set.of("eq", "contains");
              case BOOLEAN, SELECT -> Set.of("eq");
              case MULTI_SELECT -> Set.of("contains");
              default -> Set.of("eq", "gt", "gte", "lt", "lte");
            };
        if (!allowed.contains(op)) throw invalid();
        Object value =
            switch (kind) {
              case TEXT -> parts[2];
              case INTEGER, SELECT, MULTI_SELECT -> Long.valueOf(parts[2]);
              case DECIMAL -> new BigDecimal(parts[2]);
              case BOOLEAN -> {
                if (!parts[2].equals("true") && !parts[2].equals("false")) throw invalid();
                yield Boolean.valueOf(parts[2]);
              }
              case DATE -> LocalDate.parse(parts[2]);
              case DATETIME -> LocalDateTime.parse(parts[2]);
            };
        filters.add(new Filter(id, kind, op, value));
      } catch (ResponseStatusException e) {
        throw e;
      } catch (RuntimeException e) {
        throw invalid();
      }
    }
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      for (Filter f : filters) {
        Subquery<Long> sq = query.subquery(Long.class);
        Root<ItemAttribute> assignment = sq.from(ItemAttribute.class);
        List<Predicate> restrictions = new ArrayList<>();
        restrictions.add(cb.equal(assignment.get("itemId"), root.get("id")));
        restrictions.add(cb.equal(assignment.get("attributeId"), f.id()));
        if (f.kind() == Attribute.Kind.SELECT || f.kind() == Attribute.Kind.MULTI_SELECT) {
          Subquery<Long> option = sq.subquery(Long.class);
          Root<ItemAttributeOption> selected = option.from(ItemAttributeOption.class);
          option
              .select(selected.get("id"))
              .where(
                  cb.equal(selected.get("itemAttributeId"), assignment.get("id")),
                  cb.equal(selected.get("attributeOptionId"), f.value()));
          restrictions.add(cb.exists(option));
        } else {
          String field =
              switch (f.kind()) {
                case TEXT -> "textValue";
                case INTEGER -> "integerValue";
                case DECIMAL -> "decimalValue";
                case BOOLEAN -> "booleanValue";
                case DATE -> "dateValue";
                case DATETIME -> "dateTimeValue";
                default -> throw new IllegalStateException();
              };
          if (f.operator().equals("contains"))
            restrictions.add(
                cb.like(
                    cb.lower(assignment.get(field)),
                    "%" + ((String) f.value()).toLowerCase(Locale.ROOT) + "%"));
          else if (f.operator().equals("eq"))
            restrictions.add(cb.equal(assignment.get(field), f.value()));
          else
            restrictions.add(
                compare(cb, assignment.get(field), f.operator(), (Comparable<?>) f.value()));
        }
        sq.select(assignment.get("id")).where(restrictions.toArray(Predicate[]::new));
        predicates.add(cb.exists(sq));
      }
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static Predicate compare(CriteriaBuilder cb, Path field, String op, Comparable value) {
    return switch (op) {
      case "gt" -> cb.greaterThan(field, value);
      case "gte" -> cb.greaterThanOrEqualTo(field, value);
      case "lt" -> cb.lessThan(field, value);
      case "lte" -> cb.lessThanOrEqualTo(field, value);
      default -> throw invalid();
    };
  }

  private static ResponseStatusException invalid() {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid attribute filter");
  }
}
