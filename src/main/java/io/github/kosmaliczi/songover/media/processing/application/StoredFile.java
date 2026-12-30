package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.RenditionKind;

record StoredFile(RenditionKind kind, String objectKey, String contentType, Integer bitrateKbps, long sizeBytes) {
}
