package io.github.kosmaliczi.songover.media.infrastructure.audio;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AudioProber {

    private final FfprobeProperties properties;
    private final ExternalProcess externalProcess;
    private final JsonMapper jsonMapper;

    public AudioMetadata probe(Path file) {
        FfprobeOutput output = jsonMapper.readValue(run(file.toString()), FfprobeOutput.class);

        FfprobeOutput.Stream audioStream = findAudioStream(output);
        int durationMs = parseDuration(output.format());

        return new AudioMetadata(output.format().formatName(), audioStream.codecName(), durationMs);
    }

    private String run(String source) {
        List<String> command = new ArrayList<>(List.of(
                properties.path(), "-v", "error",
                "-print_format", "json", "-show_format", "-show_streams"));
        command.addAll(InputRestrictions.OPTIONS);
        command.add(source);

        ExternalProcess.Result result = externalProcess.run("ffprobe", command, properties.timeout());
        if (result.failed()) {
            String error = result.stderr().replace(source, "<file>").strip();
            throw new InvalidAudioFileException("ffprobe could not read the file: " + error);
        }
        return result.stdout();
    }

    private FfprobeOutput.Stream findAudioStream(FfprobeOutput output) {
        if (output.streams() == null) {
            throw new InvalidAudioFileException("File has no audio stream");
        }
        return output.streams().stream()
                .filter(stream -> "audio".equals(stream.codecType()))
                .findFirst()
                .orElseThrow(() -> new InvalidAudioFileException("File has no audio stream"));
    }

    private int parseDuration(FfprobeOutput.Format format) {
        if (format == null || format.duration() == null) {
            throw new InvalidAudioFileException("Unknown audio duration");
        }
        long milliseconds;
        try {
            milliseconds = Math.round(Double.parseDouble(format.duration()) * 1000);
        } catch (NumberFormatException ex) {
            throw new InvalidAudioFileException("Unknown audio duration");
        }
        if (milliseconds <= 0) {
            throw new InvalidAudioFileException("Audio is shorter than one millisecond");
        }
        return Math.toIntExact(milliseconds);
    }
}
