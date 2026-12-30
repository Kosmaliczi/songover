package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.api.MediaOwnerType;

import java.util.UUID;

public record MediaDiscardRequested(MediaOwnerType ownerType, UUID ownerId) {
}
