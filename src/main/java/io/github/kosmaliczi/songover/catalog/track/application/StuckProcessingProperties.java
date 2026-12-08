package io.github.kosmaliczi.songover.catalog.track.application;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * @param timeout       how long a track may stay in processing before it is marked as failed.
 *                      Must be longer than all processing attempts together, retries included
 * @param checkInterval how often tracks are checked
 */
@Validated
@ConfigurationProperties(prefix = "songover.catalog.stuck-processing")
record StuckProcessingProperties(
        @NotNull Duration timeout,
        @NotNull Duration checkInterval
) {
}
