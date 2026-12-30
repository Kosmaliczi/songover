package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RepresentationNotFoundException extends BaseBusinessException {

    public RepresentationNotFoundException(UUID representationId) {
        super("Representation with id " + representationId + " not found", HttpStatus.NOT_FOUND);
    }
}
