package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class ManagerIsArtistMemberException extends BaseBusinessException {

    public ManagerIsArtistMemberException(UUID artistId) {
        super("A member of artist " + artistId + " cannot be its manager", HttpStatus.CONFLICT);
    }
}
