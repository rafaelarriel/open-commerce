package com.opencommerce.partner.services;

import com.opencommerce.contact.ContactApi;
import com.opencommerce.partner.dto.PartnerRequest;
import com.opencommerce.partner.entities.Partner;
import com.opencommerce.partner.repositories.PartnerRepository;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PartnerService {
  private final PartnerRepository partners;
  private final ContactApi contacts;
  private final JdbcTemplate jdbc;

  public PartnerService(PartnerRepository partners, ContactApi contacts, JdbcTemplate jdbc) {
    this.partners = partners;
    this.contacts = contacts;
    this.jdbc = jdbc;
  }

  public record Response(
      Long id,
      Long code,
      String name,
      String tradeName,
      Partner.PersonType personType,
      Set<Partner.Kind> kinds,
      String document,
      boolean active,
      Instant createdAt,
      Instant updatedAt,
      ContactApi.Details contact) {}

  public Response create(PartnerRequest request) {
    Long code = jdbc.queryForObject("select nextval('partners_code_seq')", Long.class);
    Partner partner = new Partner(code);
    Long contactId =
        request.contact() == null || request.contact().empty()
            ? null
            : contacts.save(null, request.contact());
    partner.update(request, contactId);
    return response(partners.saveAndFlush(partner));
  }

  public Response update(Long id, PartnerRequest request) {
    Partner partner = get(id);
    Long oldContact = partner.getContactId();
    Long newContact =
        request.contact() == null || request.contact().empty()
            ? null
            : contacts.save(oldContact, request.contact());
    partner.update(request, newContact);
    partners.saveAndFlush(partner);
    if (oldContact != null && newContact == null) contacts.delete(oldContact);
    return response(partner);
  }

  public Response deactivate(Long id) {
    Partner partner = get(id);
    partner.deactivate();
    return response(partners.saveAndFlush(partner));
  }

  @Transactional(readOnly = true)
  public Response find(Long id) {
    return response(get(id));
  }

  @Transactional(readOnly = true)
  public List<Response> list() {
    return partners.findAll().stream().map(this::response).toList();
  }

  @Transactional(readOnly = true)
  public boolean isActiveManufacturer(Long id) {
    return partners
        .findById(id)
        .map(p -> p.isActive() && p.getKinds().contains(Partner.Kind.MANUFACTURER))
        .orElse(false);
  }

  @Transactional(readOnly = true)
  public boolean isActiveSupplier(Long id) {
    return partners
        .findById(id)
        .map(p -> p.isActive() && p.getKinds().contains(Partner.Kind.SUPPLIER))
        .orElse(false);
  }

  private Partner get(Long id) {
    return partners
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found"));
  }

  private Response response(Partner p) {
    return new Response(
        p.getId(),
        p.getCode(),
        p.getName(),
        p.getTradeName(),
        p.getPersonType(),
        p.getKinds(),
        p.getDocument(),
        p.isActive(),
        p.getCreatedAt(),
        p.getUpdatedAt(),
        contacts.find(p.getContactId()).orElse(null));
  }
}
