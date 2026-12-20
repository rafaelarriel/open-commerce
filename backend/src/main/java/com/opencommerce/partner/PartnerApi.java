package com.opencommerce.partner;

import com.opencommerce.partner.services.PartnerService;
import org.springframework.stereotype.Component;

@Component
public class PartnerApi {
  private final PartnerService partners;

  public PartnerApi(PartnerService partners) {
    this.partners = partners;
  }

  public boolean isActiveManufacturer(Long id) {
    return partners.isActiveManufacturer(id);
  }

  public boolean isActiveSupplier(Long id) {
    return partners.isActiveSupplier(id);
  }
}
