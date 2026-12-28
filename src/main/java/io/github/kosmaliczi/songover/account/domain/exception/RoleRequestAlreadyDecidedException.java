package io.github.kosmaliczi.songover.account.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RoleRequestAlreadyDecidedException extends BaseBusinessException {

    public RoleRequestAlreadyDecidedException(UUID requestId) {
        super("Role request with id " + requestId + " is already decided", HttpStatus.CONFLICT);
    }
}
