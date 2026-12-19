package com.opencommerce.partner.entities;

import com.opencommerce.partner.dto.PartnerRequest;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;

@Entity
@Getter
@Table(name = "partners")
public class Partner {
  public enum Kind {
    BUYER,
    SUPPLIER,
    MANUFACTURER
  }

  public enum PersonType {
    INDIVIDUAL,
    LEGAL_ENTITY
  }

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "partner_id_generator")
  @SequenceGenerator(
      name = "partner_id_generator",
      sequenceName = "partners_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(nullable = false, unique = true, updatable = false)
  private Long code;

  @Column(nullable = false)
  private String name;

  private String tradeName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PersonType personType;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "partner_kinds", joinColumns = @JoinColumn(name = "partner_id"))
  @Enumerated(EnumType.STRING)
  @Column(name = "kind", nullable = false)
  private Set<Kind> kinds = new HashSet<>();

  private String document;

  @Column(unique = true)
  private Long contactId;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  protected Partner() {}

  public Partner(Long code) {
    this.code = code;
  }

  @PrePersist
  void create() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  void touch() {
    updatedAt = Instant.now();
  }

  public void update(PartnerRequest request, Long contactId) {
    name = request.name().trim();
    tradeName = normalize(request.tradeName());
    personType = request.personType();
    kinds.clear();
    kinds.addAll(request.kinds());
    document = normalize(request.document());
    this.contactId = contactId;
  }

  private static String normalize(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  public void deactivate() {
    active = false;
  }

  public Set<Kind> getKinds() {
    return Set.copyOf(kinds);
  }
}
