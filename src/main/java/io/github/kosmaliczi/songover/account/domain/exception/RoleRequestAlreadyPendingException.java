package io.github.kosmaliczi.songover.account.domain.exception;

import io.github.kosmaliczi.songover.account.domain.model.AccountRole;
import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RoleRequestAlreadyPendingException extends BaseBusinessException {

    public RoleRequestAlreadyPendingException(UUID accountId, AccountRole role) {
        super("Account " + accountId + " already has a pending request for role " + role, HttpStatus.CONFLICT);
    }
}
