package io.github.kosmaliczi.songover.media.api;

import java.util.UUID;

public record MediaOwner(MediaOwnerType type, UUID id) {

    public static MediaOwner catalogTrack(UUID trackId) {
        return new MediaOwner(MediaOwnerType.CATALOG_TRACK, trackId);
    }
}
