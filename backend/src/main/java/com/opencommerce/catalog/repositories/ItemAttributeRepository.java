package com.opencommerce.catalog.repositories;
import java.util.List;
import java.util.Optional;
import com.opencommerce.catalog.entities.ItemAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ItemAttributeRepository extends JpaRepository<ItemAttribute, Long> {
    Optional<ItemAttribute> findByItemIdAndAttributeId(Long itemId, Long attributeId);
    List<ItemAttribute> findByItemIdOrderByAttributeIdAsc(Long itemId);
    boolean existsByAttributeId(Long id);
}
