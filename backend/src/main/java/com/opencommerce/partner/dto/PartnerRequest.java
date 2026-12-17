package com.opencommerce.partner.dto;

import com.opencommerce.partner.entities.Partner;

import java.util.Set;
import com.opencommerce.contact.ContactApi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record PartnerRequest(@NotBlank @Size(max = 255) String name, @Size(max = 255) String tradeName,
        @NotNull Partner.PersonType personType, @NotEmpty Set<Partner.@NotNull Kind> kinds,
        @Size(max = 255) String document, @Valid ContactApi.Input contact) {}
