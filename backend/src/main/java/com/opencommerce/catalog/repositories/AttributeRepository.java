package com.opencommerce.catalog.repositories;

import com.opencommerce.catalog.entities.Attribute;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AttributeRepository
    extends JpaRepository<Attribute, Long>, JpaSpecificationExecutor<Attribute> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select a from Attribute a where a.id = :id")
  Optional<Attribute> lock(@Param("id") Long id);
}
