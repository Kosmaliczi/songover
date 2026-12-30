package io.github.kosmaliczi.songover.artistry.application;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "songover.artistry.representation")
public record RepresentationProperties(
        @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal maxTotalRevenueSharePercent
) {
}
