package io.github.kosmaliczi.songover.account.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RoleRequestNotFoundException extends BaseBusinessException {

    public RoleRequestNotFoundException(UUID requestId) {
        super("Role request with id " + requestId + " not found", HttpStatus.NOT_FOUND);
    }
}
