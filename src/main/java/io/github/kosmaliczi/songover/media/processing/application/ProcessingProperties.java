package io.github.kosmaliczi.songover.media.processing.application;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param maxAttempts how many times processing is tried when it fails for a reason other than
 *                    the file itself (storage down, ffprobe missing or too slow) before the
 *                    upload is given up as failed
 */
@Validated
@ConfigurationProperties(prefix = "songover.processing")
record ProcessingProperties(
        @Min(1) int maxAttempts
) {
}
