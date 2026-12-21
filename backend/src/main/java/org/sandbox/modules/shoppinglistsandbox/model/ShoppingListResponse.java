package org.sandbox.modules.shoppinglistsandbox.model;

import java.math.BigDecimal;

public record ShoppingListResponse(Long id, String name, String description, boolean active, boolean favorite,
                                   long itemCount, BigDecimal totalPrice) {
}
