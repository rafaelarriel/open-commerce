package com.opencommerce.contact.services;

import com.opencommerce.contact.ContactApi.Input;
import com.opencommerce.contact.ContactApi.Details;
import java.util.Optional;
import com.opencommerce.contact.entities.Contact;
import com.opencommerce.contact.repositories.ContactRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class ContactService {
    private final ContactRepository repository;
    private final Validator validator;

    public ContactService(ContactRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public Long save(Long id, Input input) {
        var violations = validator.validate(input);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
        if (input.empty()) throw new IllegalArgumentException("Contact must have an email or phone");
        Contact contact = id == null ? new Contact() : repository.findById(id).orElseThrow();
        contact.update(input.email(), input.phone());
        return repository.saveAndFlush(contact).getId();
    }

    public Optional<Details> find(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id).map(c -> new Details(c.getId(), c.getEmail(), c.getPhone(), c.getCreatedAt(), c.getUpdatedAt()));
    }

    public void delete(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
