package com.opencommerce.catalog.repositories;

import com.opencommerce.catalog.entities.ItemSupplier;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ItemSupplierRepository
    extends JpaRepository<ItemSupplier, Long>, JpaSpecificationExecutor<ItemSupplier> {
  Optional<ItemSupplier> findByItemIdAndSupplierId(Long itemId, Long supplierId);

  Optional<ItemSupplier> findByItemIdAndPreferredTrue(Long itemId);
}
