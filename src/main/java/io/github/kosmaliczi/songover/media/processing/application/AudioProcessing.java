package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;

public interface AudioProcessing {

    void requestProcessing(Upload upload);
}
