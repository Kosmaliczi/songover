package io.github.kosmaliczi.songover.artistry.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RepresentationStarted(
        UUID representationId,
        UUID artistId,
        UUID managerAccountId,
        BigDecimal revenueSharePercent,
        Instant startedAt
) {
}
