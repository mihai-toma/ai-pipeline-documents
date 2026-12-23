package org.sandbox.modules.shoppinglistsandbox.repository;

import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    List<Item> findAll(Sort sort);

    @EntityGraph(attributePaths = "category")
    List<Item> findByCategoryId(Long categoryId, Sort sort);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
