package org.sandbox.modules.shoppinglistsandbox.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddItemRequest(@NotNull Long itemId, @Min(1) Integer quantity) {
}
