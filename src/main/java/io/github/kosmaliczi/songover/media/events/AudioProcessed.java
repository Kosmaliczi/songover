package io.github.kosmaliczi.songover.media.events;

import io.github.kosmaliczi.songover.media.api.MediaOwnerType;

import java.util.UUID;

public record AudioProcessed(UUID uploadId, MediaOwnerType ownerType, UUID ownerId, int durationMs) {
}
