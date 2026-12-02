package io.github.kosmaliczi.songover.media.upload.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

public class UnsupportedAudioFormatException extends BaseBusinessException {

    public UnsupportedAudioFormatException(String filename) {
        super("File '" + filename + "' is not supported. Only WAV, FLAC and MP3 files are allowed", HttpStatus.BAD_REQUEST);
    }
}
