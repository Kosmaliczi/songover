package io.github.kosmaliczi.songover.media.upload.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class UploadTrackAccessDeniedException extends BaseBusinessException {

    public UploadTrackAccessDeniedException(UUID trackId) {
        super("You are not allowed to upload audio for track " + trackId, HttpStatus.FORBIDDEN);
    }
}
