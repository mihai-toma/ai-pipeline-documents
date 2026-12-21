package org.sandbox.modules.shoppinglistsandbox.repository;

import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {

    Page<ShoppingList> findByActiveTrue(Pageable pageable);

    List<ShoppingList> findByFavoriteTrue();

    Optional<ShoppingList> findFirstByFavoriteTrueOrderByIdAsc();
}
