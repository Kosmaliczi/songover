package io.github.kosmaliczi.songover.catalog.track.domain.exception;

import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class TrackNotDeletableException extends BaseBusinessException {

    public TrackNotDeletableException(UUID trackId, TrackStatus status) {
        super("Track " + trackId + " cannot be deleted in status " + status
                + ". Only DRAFT, READY and FAILED tracks can be deleted", HttpStatus.CONFLICT);
    }
}
