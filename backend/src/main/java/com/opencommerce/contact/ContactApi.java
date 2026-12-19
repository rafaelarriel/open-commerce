package com.opencommerce.contact;

import com.opencommerce.contact.services.ContactService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ContactApi {
  private final ContactService service;

  public ContactApi(ContactService service) {
    this.service = service;
  }

  public record Input(@Email @Size(max = 255) String email, @Size(max = 255) String phone) {
    public Input {
      email = normalize(email);
      phone = normalize(phone);
    }

    private static String normalize(String value) {
      return value == null || value.isBlank() ? null : value.trim();
    }

    public boolean empty() {
      return email == null && phone == null;
    }
  }

  public record Details(
      Long id, String email, String phone, Instant createdAt, Instant updatedAt) {}

  public Long save(Long id, Input input) {
    return service.save(id, input);
  }

  public Optional<Details> find(Long id) {
    return service.find(id);
  }

  public void delete(Long id) {
    service.delete(id);
  }
}
