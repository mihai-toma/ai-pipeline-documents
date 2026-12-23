package org.sandbox.modules.shoppinglistsandbox.repository;

import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingListItem;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {

    Optional<ShoppingListItem> findByShoppingListIdAndItemId(Long shoppingListId, Long itemId);

    long countByShoppingListId(Long shoppingListId);

    /** Rows of {list id, sum of price x quantity} for the lists that have lines; lists with no lines are missing. */
    @Query("select l.shoppingList.id, sum(l.item.price * l.quantity) from ShoppingListItem l "
            + "where l.shoppingList.id in :listIds group by l.shoppingList.id")
    List<Object[]> sumTotalPriceByShoppingListIdIn(Collection<Long> listIds);

    @EntityGraph(attributePaths = {"item", "item.category"})
    List<ShoppingListItem> findByShoppingListId(Long shoppingListId, Sort sort);

    @EntityGraph(attributePaths = "shoppingList")
    List<ShoppingListItem> findByItemId(Long itemId, Sort sort);

    void deleteByItemId(Long itemId);
}
