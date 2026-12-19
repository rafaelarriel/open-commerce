package com.opencommerce.catalog.repositories;
import java.util.List;
import java.util.Optional;
import com.opencommerce.catalog.entities.AttributeOption;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AttributeOptionRepository extends JpaRepository<AttributeOption, Long> {
    List<AttributeOption> findByAttributeIdOrderByPositionAscIdAsc(Long id);
    Optional<AttributeOption> findByIdAndAttributeId(Long id, Long attributeId);
    boolean existsByAttributeId(Long id);
}
