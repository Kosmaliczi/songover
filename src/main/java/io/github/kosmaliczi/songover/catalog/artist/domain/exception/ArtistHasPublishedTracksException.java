package io.github.kosmaliczi.songover.catalog.artist.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class ArtistHasPublishedTracksException extends BaseBusinessException {

    public ArtistHasPublishedTracksException(UUID artistId) {
        super("Artist " + artistId + " has published tracks, unpublish them first", HttpStatus.CONFLICT);
    }
}
