package com.opencommerce.contact.entities;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;

@Entity
@Getter
@Table(name = "contacts")
public class Contact {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "contact_id_generator")
  @SequenceGenerator(
      name = "contact_id_generator",
      sequenceName = "contacts_id_seq",
      allocationSize = 1)
  private Long id;

  private String email;
  private String phone;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  public Contact() {}

  @PrePersist
  void create() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  void touch() {
    updatedAt = Instant.now();
  }

  public void update(String email, String phone) {
    this.email = email;
    this.phone = phone;
  }
}
