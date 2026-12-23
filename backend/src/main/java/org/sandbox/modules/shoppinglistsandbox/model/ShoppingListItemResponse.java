package org.sandbox.modules.shoppinglistsandbox.model;

import java.math.BigDecimal;

public record ShoppingListItemResponse(Long itemId, String name, BigDecimal price, int quantity, boolean checked,
                                       CategoryResponse category) {
}
