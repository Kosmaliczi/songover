package io.github.kosmaliczi.songover.artistry.access;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class ArtistAccessDeniedException extends BaseBusinessException {

    public ArtistAccessDeniedException(UUID artistId) {
        super("You are not allowed to manage artist " + artistId, HttpStatus.FORBIDDEN);
    }
}
