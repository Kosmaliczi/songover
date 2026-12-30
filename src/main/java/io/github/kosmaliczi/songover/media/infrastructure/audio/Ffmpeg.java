package io.github.kosmaliczi.songover.media.infrastructure.audio;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
class Ffmpeg {

    private static final int MAX_ERROR_LENGTH = 1000;

    private final FfmpegProperties properties;
    private final ExternalProcess externalProcess;

    String run(Path source, List<String> outputOptions) {
        List<String> command = new ArrayList<>(List.of(
                properties.path(), "-hide_banner", "-nostats", "-nostdin", "-y"));
        command.addAll(InputRestrictions.OPTIONS);
        command.addAll(List.of("-i", source.toString(), "-map", "0:a:0"));
        command.addAll(outputOptions);

        ExternalProcess.Result result = externalProcess.run("ffmpeg", command, properties.timeout());
        if (result.failed()) {
            throw new IllegalStateException("ffmpeg failed with code " + result.exitCode() + ": "
                    + endOf(result.stderr().replace(source.toString(), "<file>").strip()));
        }
        return result.stderr();
    }

    private String endOf(String error) {
        return error.substring(Math.max(0, error.length() - MAX_ERROR_LENGTH));
    }
}
