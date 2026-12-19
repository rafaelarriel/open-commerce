package com.opencommerce.catalog.entities;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Getter
@Table(name = "item_attribute_options")
public class ItemAttributeOption {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "item_attribute_option_seq")
  @SequenceGenerator(
      name = "item_attribute_option_seq",
      sequenceName = "item_attribute_options_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(nullable = false, updatable = false)
  private Long itemAttributeId;

  @Column(nullable = false, updatable = false)
  private Long attributeOptionId;

  @Column(nullable = false, updatable = false)
  private Long attributeId;

  protected ItemAttributeOption() {}

  public ItemAttributeOption(Long assignmentId, Long optionId, Long attributeId) {
    this.itemAttributeId = assignmentId;
    this.attributeOptionId = optionId;
    this.attributeId = attributeId;
  }
}
