package com.opencommerce.catalog.repositories;

import com.opencommerce.catalog.entities.ItemAttributeOption;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemAttributeOptionRepository extends JpaRepository<ItemAttributeOption, Long> {
  List<ItemAttributeOption> findByItemAttributeIdOrderByAttributeOptionIdAsc(Long id);

  List<ItemAttributeOption> findByItemAttributeIdInOrderByAttributeOptionIdAsc(List<Long> ids);

  void deleteByItemAttributeId(Long id);
}
