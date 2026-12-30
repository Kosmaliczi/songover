package io.github.kosmaliczi.songover.artistry.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record RepresentationRequest(
        @NotNull(message = "Artist id is required")
        UUID artistId,

        @NotNull(message = "Revenue share is required")
        @DecimalMin(value = "0", message = "Revenue share must not be negative")
        @DecimalMax(value = "100", message = "Revenue share must not be greater than 100")
        @Digits(integer = 3, fraction = 2, message = "Revenue share can have at most 2 decimal places")
        BigDecimal revenueSharePercent
) {
}
