package io.github.kosmaliczi.songover.media.processing.application;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;


@Validated
@ConfigurationProperties(prefix = "songover.processing")
record ProcessingProperties(
        @Min(1) int maxAttempts,
        @Min(1) int concurrency
) {
}
