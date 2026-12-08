package io.github.kosmaliczi.songover.common.events;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * @param interval    how often failed event publications are looked for
 * @param minAge      how long a publication waits after its last attempt before it is tried again
 * @param maxAttempts how many times a publication is resubmitted at most; after that it stays
 *                    failed in {@code event_publication} for a person to look at. Must be higher
 *                    than any limit a listener counts itself (such as {@code songover.processing.max-attempts}),
 *                    or that listener never gets to give up on its own terms
 */
@Validated
@ConfigurationProperties(prefix = "songover.events.resubmission")
public record EventResubmissionProperties(
        @NotNull Duration interval,
        @NotNull Duration minAge,
        @Min(1) int maxAttempts
) {
}
