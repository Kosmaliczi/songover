package io.github.kosmaliczi.songover.media.infrastructure.audio;

import java.math.BigDecimal;

public record Loudness(
        BigDecimal integratedLufs,
        BigDecimal truePeakDbtp
) {
}
