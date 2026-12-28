package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RepresentationAlreadyOpenException extends BaseBusinessException {

    public RepresentationAlreadyOpenException(UUID artistId) {
        super("You already have a pending or active representation of artist " + artistId, HttpStatus.CONFLICT);
    }
}
