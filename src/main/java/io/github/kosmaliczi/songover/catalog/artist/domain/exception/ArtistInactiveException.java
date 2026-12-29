package io.github.kosmaliczi.songover.catalog.artist.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class ArtistInactiveException extends BaseBusinessException {

    public ArtistInactiveException(UUID artistId) {
        super("Artist " + artistId + " is inactive", HttpStatus.CONFLICT);
    }
}
