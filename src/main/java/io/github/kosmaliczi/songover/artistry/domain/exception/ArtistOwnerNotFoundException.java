package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class ArtistOwnerNotFoundException extends BaseBusinessException {

    public ArtistOwnerNotFoundException(UUID artistId) {
        super("Artist " + artistId + " does not exist or has no owner", HttpStatus.NOT_FOUND);
    }
}
