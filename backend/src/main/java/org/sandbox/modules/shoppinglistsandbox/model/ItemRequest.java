package org.sandbox.modules.shoppinglistsandbox.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ItemRequest(
        @NotBlank @Size(max = 255) String name,
        // not @Digits: it overflows on a huge exponent such as 1e2147483647 and lets it through
        @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("99999999.99") BigDecimal price,
        @Size(max = 255) String description,
        @NotNull Long categoryId) {

    /** Trims the name and cuts the price to 2 decimals before validation, so it checks what is saved. */
    public ItemRequest {
        name = name == null ? null : name.strip();
        if (price != null && price.scale() > 2) {
            // setScale overflows on a huge negative exponent, so anything under a cent becomes 0 and is rejected
            price = price.compareTo(new BigDecimal("0.01")) < 0 ? BigDecimal.ZERO
                    : price.setScale(2, RoundingMode.DOWN);
        }
    }
}
