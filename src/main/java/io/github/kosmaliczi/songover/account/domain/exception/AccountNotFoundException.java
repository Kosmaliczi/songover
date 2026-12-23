package io.github.kosmaliczi.songover.account.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class AccountNotFoundException extends BaseBusinessException {

    public AccountNotFoundException(UUID accountId) {
        super("Account with id " + accountId + " not found", HttpStatus.NOT_FOUND);
    }
}
