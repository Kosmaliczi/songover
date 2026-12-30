package io.github.kosmaliczi.songover.catalog.album.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class AlbumHasPublishedTracksException extends BaseBusinessException {

    public AlbumHasPublishedTracksException(UUID albumId) {
        super("Album " + albumId + " has published tracks, unpublish them first", HttpStatus.CONFLICT);
    }
}
