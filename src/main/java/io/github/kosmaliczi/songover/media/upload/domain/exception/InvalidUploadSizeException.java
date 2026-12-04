package io.github.kosmaliczi.songover.media.upload.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

public class InvalidUploadSizeException extends BaseBusinessException {

    public InvalidUploadSizeException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
