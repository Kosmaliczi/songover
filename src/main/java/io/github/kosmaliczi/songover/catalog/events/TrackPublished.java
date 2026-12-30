package io.github.kosmaliczi.songover.catalog.events;

import java.util.UUID;

public record TrackPublished(UUID trackId, UUID artistId) {
}
