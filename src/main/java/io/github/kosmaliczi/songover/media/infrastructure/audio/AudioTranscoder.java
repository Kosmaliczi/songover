package io.github.kosmaliczi.songover.media.infrastructure.audio;

import io.github.kosmaliczi.songover.media.infrastructure.audio.LoudnormOutput.Measurement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AudioTranscoder {

    private static final String CONTENT_TYPE = "audio/mp4";
    private static final String STEREO = "aformat=channel_layouts=stereo";
    private static final BigDecimal DEFAULT_LOUDNESS_RANGE = BigDecimal.valueOf(11);
    private static final BigDecimal MAX_LOUDNESS_RANGE = BigDecimal.valueOf(50);

    private final FfmpegProperties properties;
    private final Ffmpeg ffmpeg;
    private final JsonMapper jsonMapper;

    public TranscodedAudio transcode(Path source, Path target) {
        Optional<Measurement> measurement = measure(source);
        encode(source, target, measurement);
        return new TranscodedAudio(CONTENT_TYPE, properties.streamBitrateKbps(), sizeOf(target),
                measurement.map(measured -> new Loudness(measured.integrated(), measured.truePeak())));
    }

    private Optional<Measurement> measure(Path source) {
        String filter = STEREO + "," + loudnorm(DEFAULT_LOUDNESS_RANGE) + ":print_format=json";
        String output = ffmpeg.run(source, List.of("-af", filter, "-f", "null", "-"));

        int start = output.lastIndexOf('{');
        int end = output.lastIndexOf('}');
        if (start < 0 || end < start) {
            throw new IllegalStateException("ffmpeg did not report loudness");
        }
        return jsonMapper.readValue(output.substring(start, end + 1), LoudnormOutput.class).toMeasurement();
    }

    private void encode(Path source, Path target, Optional<Measurement> measurement) {
        String filter = measurement.map(measured -> STEREO + "," + normalization(measured)).orElse(STEREO);
        ffmpeg.run(source, List.of(
                "-af", filter,
                "-map_metadata", "-1", "-map_chapters", "-1",
                "-c:a", "aac", "-b:a", properties.streamBitrateKbps() + "k", "-ar", "48000",
                "-movflags", "+faststart",
                "-f", "mp4", target.toString()));
    }

    private String normalization(Measurement measured) {
        BigDecimal range = measured.range().max(DEFAULT_LOUDNESS_RANGE).min(MAX_LOUDNESS_RANGE);
        return loudnorm(range)
                + ":measured_I=" + measured.integrated().toPlainString()
                + ":measured_TP=" + measured.truePeak().toPlainString()
                + ":measured_LRA=" + measured.range().toPlainString()
                + ":measured_thresh=" + measured.threshold().toPlainString()
                + ":offset=" + measured.offset().toPlainString()
                + ":linear=true";
    }

    private String loudnorm(BigDecimal range) {
        return "loudnorm=I=" + properties.targetLoudnessLufs().toPlainString()
                + ":TP=" + properties.maxTruePeakDbtp().toPlainString()
                + ":LRA=" + range.toPlainString();
    }

    private long sizeOf(Path file) {
        try {
            return Files.size(file);
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read the size of the transcoded file", ex);
        }
    }
}
