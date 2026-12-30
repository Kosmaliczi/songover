package io.github.kosmaliczi.songover.media.infrastructure.audio;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "songover.ffmpeg")
public record FfmpegProperties(
        @NotBlank String path,
        @NotNull Duration timeout,
        @Min(32) @Max(512) int streamBitrateKbps,
        @NotNull @DecimalMin("-70") @DecimalMax("-5") BigDecimal targetLoudnessLufs,
        @NotNull @DecimalMin("-9") @DecimalMax("0") BigDecimal maxTruePeakDbtp,
        @Min(100) @Max(10000) int waveformPoints
) {
}
