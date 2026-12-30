package io.github.kosmaliczi.songover.media.infrastructure.audio;

import java.util.Optional;

public record TranscodedAudio(
        String contentType,
        int bitrateKbps,
        long sizeBytes,
        Optional<Loudness> sourceLoudness
) {
}
