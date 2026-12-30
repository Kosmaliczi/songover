package io.github.kosmaliczi.songover.media.infrastructure.audio;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Optional;

@JsonIgnoreProperties(ignoreUnknown = true)
record LoudnormOutput(
        @JsonProperty("input_i") String integrated,
        @JsonProperty("input_tp") String truePeak,
        @JsonProperty("input_lra") String range,
        @JsonProperty("input_thresh") String threshold,
        @JsonProperty("target_offset") String offset
) {

    private static final BigDecimal MIN = BigDecimal.valueOf(-99);
    private static final BigDecimal MAX = BigDecimal.valueOf(99);

    Optional<Measurement> toMeasurement() {
        try {
            Measurement measurement = new Measurement(
                    new BigDecimal(integrated), new BigDecimal(truePeak), new BigDecimal(range),
                    new BigDecimal(threshold), new BigDecimal(offset));
            return Optional.of(measurement).filter(Measurement::isUsable);
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    record Measurement(
            BigDecimal integrated,
            BigDecimal truePeak,
            BigDecimal range,
            BigDecimal threshold,
            BigDecimal offset
    ) {

        private boolean isUsable() {
            return isBetween(integrated, MIN, BigDecimal.ZERO)
                    && isBetween(truePeak, MIN, MAX)
                    && isBetween(range, BigDecimal.ZERO, MAX)
                    && isBetween(threshold, MIN, BigDecimal.ZERO)
                    && isBetween(offset, MIN, MAX);
        }

        private static boolean isBetween(BigDecimal value, BigDecimal min, BigDecimal max) {
            return value.compareTo(min) >= 0 && value.compareTo(max) <= 0;
        }
    }
}
