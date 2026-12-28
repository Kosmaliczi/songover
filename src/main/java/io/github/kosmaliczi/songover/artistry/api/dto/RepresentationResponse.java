package io.github.kosmaliczi.songover.artistry.api.dto;

import io.github.kosmaliczi.songover.artistry.domain.model.RepresentationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RepresentationResponse(
        UUID id,
        UUID artistId,
        UUID managerAccountId,
        String managerName,
        RepresentationStatus status,
        BigDecimal revenueSharePercent,
        Instant invitedAt,
        Instant startedAt,
        Instant endedAt
) {
}
