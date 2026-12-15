package io.github.kosmaliczi.songover.media.upload.domain.model;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public enum AudioFormat {
    MP3("mp3", "mp3", "audio/mpeg"),
    WAV("wav", "wav", "audio/wav", "audio/x-wav"),
    FLAC("flac", "flac", "audio/flac");

    private final String extension;
    private final String demuxer;
    private final List<String> contentTypes;

    AudioFormat(String extension, String demuxer, String... contentTypes) {
        this.extension = extension;
        this.demuxer = demuxer;
        this.contentTypes = List.of(contentTypes);
    }

    public String contentType() {
        return contentTypes.getFirst();
    }

    public String demuxer() {
        return demuxer;
    }

    public static Optional<AudioFormat> fromFilename(String filename) {
        if (filename == null) {
            return Optional.empty();
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return Optional.empty();
        }
        String extension = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(format -> format.extension.equals(extension))
                .findFirst();
    }

    public static Optional<AudioFormat> fromContentType(String contentType) {
        if (contentType == null) {
            return Optional.empty();
        }
        String normalized = contentType.strip().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(format -> format.contentTypes.contains(normalized))
                .findFirst();
    }

    public static String supportedNames() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }
}
