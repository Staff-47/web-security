package ua.chnu.websecurity.item;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Body for PATCH: every field is optional. */
public record ItemPatchRequest(
        @Size(min = 1, max = 200) String name,
        @Size(max = 2000) String description,
        @PositiveOrZero BigDecimal price,
        @PositiveOrZero Integer quantity) {
}
