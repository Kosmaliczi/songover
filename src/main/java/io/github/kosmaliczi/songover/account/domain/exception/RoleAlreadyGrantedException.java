package io.github.kosmaliczi.songover.account.domain.exception;

import io.github.kosmaliczi.songover.account.domain.model.AccountRole;
import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RoleAlreadyGrantedException extends BaseBusinessException {

    public RoleAlreadyGrantedException(UUID accountId, AccountRole role) {
        super("Account " + accountId + " already has role " + role, HttpStatus.CONFLICT);
    }
}
