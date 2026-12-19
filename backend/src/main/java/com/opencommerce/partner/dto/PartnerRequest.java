package com.opencommerce.partner.dto;

import com.opencommerce.contact.ContactApi;
import com.opencommerce.partner.entities.Partner;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Set;

public record PartnerRequest(
    @NotBlank @Size(max = 255) String name,
    @Size(max = 255) String tradeName,
    @NotNull Partner.PersonType personType,
    @NotEmpty Set<Partner.@NotNull Kind> kinds,
    @Size(max = 255) String document,
    @Valid ContactApi.Input contact) {}
