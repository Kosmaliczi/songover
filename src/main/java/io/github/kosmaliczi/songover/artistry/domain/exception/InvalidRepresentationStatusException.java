package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.artistry.domain.model.RepresentationStatus;
import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class InvalidRepresentationStatusException extends BaseBusinessException {

    public InvalidRepresentationStatusException(UUID representationId, RepresentationStatus current,
                                                RepresentationStatus target) {
        super("Representation " + representationId + " cannot change status from "
                + current + " to " + target, HttpStatus.CONFLICT);
    }
}
