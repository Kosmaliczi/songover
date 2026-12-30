package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioMetadata;
import io.github.kosmaliczi.songover.media.infrastructure.audio.Loudness;

import java.util.List;
import java.util.Optional;

record ProcessedAudio(AudioMetadata metadata, Optional<Loudness> loudness, List<StoredFile> files) {
}
