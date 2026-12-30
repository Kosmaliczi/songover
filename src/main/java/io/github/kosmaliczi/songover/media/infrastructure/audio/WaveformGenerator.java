package io.github.kosmaliczi.songover.media.infrastructure.audio;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WaveformGenerator {

    public static final String CONTENT_TYPE = "application/json";

    private static final String SAMPLE_RATE = "8000";
    private static final int BUFFER_SIZE = 1 << 16;
    private static final int MAX_PEAK = 100;

    private final FfmpegProperties properties;
    private final Ffmpeg ffmpeg;
    private final JsonMapper jsonMapper;

    public byte[] generate(Path source, Path workDirectory) {
        Path samples = workDirectory.resolve("waveform.pcm");
        ffmpeg.run(source, List.of("-ac", "1", "-ar", SAMPLE_RATE, "-c:a", "pcm_s16be",
                "-f", "s16be", samples.toString()));
        return jsonMapper.writeValueAsBytes(new Waveform(Waveform.CURRENT_VERSION, scale(readPeaks(samples))));
    }

    private int[] readPeaks(Path samples) {
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(samples), BUFFER_SIZE))) {
            long count = Files.size(samples) / Short.BYTES;
            int[] peaks = new int[(int) Math.min(properties.waveformPoints(), count)];
            for (long index = 0; index < count; index++) {
                int point = (int) (index * peaks.length / count);
                peaks[point] = Math.max(peaks[point], Math.abs(input.readShort()));
            }
            return peaks;
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read decoded samples", ex);
        }
    }

    private List<Integer> scale(int[] peaks) {
        int highest = Math.max(1, Arrays.stream(peaks).max().orElse(1));
        return Arrays.stream(peaks)
                .map(peak -> Math.round((float) peak * MAX_PEAK / highest))
                .boxed()
                .toList();
    }
}
