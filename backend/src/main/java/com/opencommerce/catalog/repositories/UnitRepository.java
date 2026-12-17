package com.opencommerce.catalog.repositories;

import java.util.Optional;
import com.opencommerce.catalog.entities.UnitOfMeasure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UnitRepository extends JpaRepository<UnitOfMeasure, Long>, JpaSpecificationExecutor<UnitOfMeasure> {
    Optional<UnitOfMeasure> findByCode(String code);
}
