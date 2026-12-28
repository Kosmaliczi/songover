package io.github.kosmaliczi.songover.catalog.events;

import java.util.UUID;

public record TrackUnpublished(UUID trackId, UUID artistId) {
}
