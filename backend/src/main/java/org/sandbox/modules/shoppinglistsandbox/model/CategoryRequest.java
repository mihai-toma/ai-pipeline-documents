package org.sandbox.modules.shoppinglistsandbox.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(@NotBlank @Size(max = 255) String name) {

    /** Trims before validation, so the length limit applies to the name that is saved. */
    public CategoryRequest {
        name = name == null ? null : name.strip();
    }
}
