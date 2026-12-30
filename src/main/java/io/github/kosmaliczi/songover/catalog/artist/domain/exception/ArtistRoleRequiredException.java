package io.github.kosmaliczi.songover.catalog.artist.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

public class ArtistRoleRequiredException extends BaseBusinessException {

    public ArtistRoleRequiredException() {
        super("Role ARTIST is required to create an artist profile", HttpStatus.FORBIDDEN);
    }
}
