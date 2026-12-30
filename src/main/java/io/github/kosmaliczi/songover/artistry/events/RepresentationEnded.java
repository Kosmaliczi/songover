package io.github.kosmaliczi.songover.artistry.events;

import java.time.Instant;
import java.util.UUID;

public record RepresentationEnded(
        UUID representationId,
        UUID artistId,
        UUID managerAccountId,
        Instant endedAt
) {
}
