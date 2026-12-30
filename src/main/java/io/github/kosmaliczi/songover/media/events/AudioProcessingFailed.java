package io.github.kosmaliczi.songover.media.events;

import io.github.kosmaliczi.songover.media.api.MediaOwnerType;

import java.util.UUID;

public record AudioProcessingFailed(UUID uploadId, MediaOwnerType ownerType, UUID ownerId, String reason) {
}
