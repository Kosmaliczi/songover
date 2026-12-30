package io.github.kosmaliczi.songover.common.events;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "songover.events.resubmission")
public record EventResubmissionProperties(
        @NotNull Duration interval,
        @NotNull Duration minAge,
        @Min(1) int maxAttempts
) {
}
