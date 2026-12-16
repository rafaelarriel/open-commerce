package com.opencommerce.contact.internal;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "contacts")
public class Contact {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "contact_id_generator")
    @SequenceGenerator(name = "contact_id_generator", sequenceName = "contacts_id_seq", allocationSize = 1)
    private Long id;
    private String email;
    private String phone;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;

    public Contact() {}
    @PrePersist void create() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void touch() { updatedAt = Instant.now(); }
    public void update(String email, String phone) { this.email = email; this.phone = phone; }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
