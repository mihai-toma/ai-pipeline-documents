package org.sandbox.modules.shoppinglistsandbox.model;

import java.math.BigDecimal;

public record ItemResponse(Long id, String name, BigDecimal price, String description,
                           CategoryResponse category, boolean userCreated) {
}
