package com.opencommerce.partner.controllers;

import com.opencommerce.partner.dto.PartnerRequest;
import com.opencommerce.partner.services.PartnerService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/partners")
class PartnerController {
  private final PartnerService partners;

  PartnerController(PartnerService partners) {
    this.partners = partners;
  }

  @PostMapping
  ResponseEntity<PartnerService.Response> create(@Valid @RequestBody PartnerRequest request) {
    var result = partners.create(request);
    return ResponseEntity.created(URI.create("/partners/" + result.id())).body(result);
  }

  @GetMapping
  List<PartnerService.Response> list() {
    return partners.list();
  }

  @GetMapping("/{id}")
  PartnerService.Response find(@PathVariable Long id) {
    return partners.find(id);
  }

  @PutMapping("/{id}")
  PartnerService.Response update(
      @PathVariable Long id, @Valid @RequestBody PartnerRequest request) {
    return partners.update(id, request);
  }

  @DeleteMapping("/{id}")
  PartnerService.Response deactivate(@PathVariable Long id) {
    return partners.deactivate(id);
  }
}
