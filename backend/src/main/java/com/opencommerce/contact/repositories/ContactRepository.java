package com.opencommerce.contact.repositories;

import com.opencommerce.contact.entities.Contact;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact, Long> {}
