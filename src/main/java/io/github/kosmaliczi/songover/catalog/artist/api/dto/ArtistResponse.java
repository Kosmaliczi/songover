package io.github.kosmaliczi.songover.catalog.artist.api.dto;

import io.github.kosmaliczi.songover.catalog.artist.domain.model.ArtistStatus;

import java.time.Instant;
import java.util.UUID;

public record ArtistResponse(
        UUID id,
        String name,
        String description,
        ArtistStatus status,
        Instant createdAt
) {
}
