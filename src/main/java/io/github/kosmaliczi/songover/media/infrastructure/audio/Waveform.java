package io.github.kosmaliczi.songover.media.infrastructure.audio;

import java.util.List;

record Waveform(int version, List<Integer> peaks) {

    static final int CURRENT_VERSION = 1;
}
