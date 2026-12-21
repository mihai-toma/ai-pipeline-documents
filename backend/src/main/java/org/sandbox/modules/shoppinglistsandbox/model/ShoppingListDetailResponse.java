package org.sandbox.modules.shoppinglistsandbox.model;

import java.math.BigDecimal;
import java.util.List;

public record ShoppingListDetailResponse(Long id, String name, String description, boolean active, boolean favorite,
                                         int itemCount, BigDecimal totalPrice, List<ShoppingListItemResponse> items) {
}
