package io.github.kosmaliczi.songover.media.upload.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import io.github.kosmaliczi.songover.media.upload.domain.model.AudioFormat;
import org.springframework.http.HttpStatus;

public class UnsupportedAudioFormatException extends BaseBusinessException {

    private UnsupportedAudioFormatException(String subject) {
        super(subject + " is not supported. Allowed formats: " + AudioFormat.supportedNames(), HttpStatus.BAD_REQUEST);
    }

    public static UnsupportedAudioFormatException forFilename(String filename) {
        return new UnsupportedAudioFormatException("File '" + filename + "'");
    }

    public static UnsupportedAudioFormatException forContentType(String contentType) {
        return new UnsupportedAudioFormatException("Content type '" + contentType + "'");
    }
}
