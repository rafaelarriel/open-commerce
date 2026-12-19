package com.opencommerce.catalog.repositories;
import java.util.List;
import com.opencommerce.catalog.entities.ItemAttributeOption;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ItemAttributeOptionRepository extends JpaRepository<ItemAttributeOption, Long> {
    List<ItemAttributeOption> findByItemAttributeIdOrderByAttributeOptionIdAsc(Long id);
    List<ItemAttributeOption> findByItemAttributeIdInOrderByAttributeOptionIdAsc(List<Long> ids);
    void deleteByItemAttributeId(Long id);
}
