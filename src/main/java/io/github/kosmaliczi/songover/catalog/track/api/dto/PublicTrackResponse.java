package io.github.kosmaliczi.songover.catalog.track.api.dto;

import java.util.UUID;

public record PublicTrackResponse(
        UUID id,
        String title,
        boolean explicit,
        UUID artistId,
        String artistName,
        UUID albumId,
        String albumTitle,
        Integer trackNumber,
        Integer durationMs
) {
}
