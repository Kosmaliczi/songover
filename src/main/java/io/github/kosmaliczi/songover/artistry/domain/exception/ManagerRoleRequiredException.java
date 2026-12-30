package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

public class ManagerRoleRequiredException extends BaseBusinessException {

    public ManagerRoleRequiredException() {
        super("Role MANAGER is required to represent an artist", HttpStatus.FORBIDDEN);
    }
}
