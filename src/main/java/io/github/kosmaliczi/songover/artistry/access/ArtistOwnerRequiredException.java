package io.github.kosmaliczi.songover.artistry.access;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class ArtistOwnerRequiredException extends BaseBusinessException {

    public ArtistOwnerRequiredException(UUID artistId) {
        super("Only the owner of artist " + artistId + " can do this", HttpStatus.FORBIDDEN);
    }
}
