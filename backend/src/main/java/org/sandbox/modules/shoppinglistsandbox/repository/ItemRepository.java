package org.sandbox.modules.shoppinglistsandbox.repository;

import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}
