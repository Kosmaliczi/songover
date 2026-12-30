package io.github.kosmaliczi.songover.media.infrastructure.audio;

import io.github.kosmaliczi.songover.media.upload.domain.model.AudioFormat;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

final class InputRestrictions {

    static final List<String> OPTIONS = List.of(
            "-format_whitelist", Arrays.stream(AudioFormat.values())
                    .map(AudioFormat::demuxer)
                    .collect(Collectors.joining(",")),
            "-protocol_whitelist", "file");

    private InputRestrictions() {
    }
}
