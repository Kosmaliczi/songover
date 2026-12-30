package io.github.kosmaliczi.songover.media.processing.application;

import java.util.UUID;

public interface AudioProcessing {

    void requestProcessing(UUID uploadId);
}
