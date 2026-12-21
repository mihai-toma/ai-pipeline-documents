package org.sandbox.modules.shoppinglistsandbox.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateShoppingListRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String description) {
}
