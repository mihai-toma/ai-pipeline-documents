package org.sandbox.modules.shoppinglistsandbox.repository;

import org.sandbox.modules.shoppinglistsandbox.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Optional<Category> findByNameAndUserCreatedFalse(String name);
}
