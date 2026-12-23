package io.github.kosmaliczi.songover.account.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class AccountBlockedException extends BaseBusinessException {

    public AccountBlockedException(UUID accountId) {
        super("Account " + accountId + " is blocked", HttpStatus.FORBIDDEN);
    }
}
