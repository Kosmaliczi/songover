package io.github.kosmaliczi.songover.account.application;

import io.github.kosmaliczi.songover.account.api.dto.AccountResponse;
import io.github.kosmaliczi.songover.account.api.mapper.AccountMapper;
import io.github.kosmaliczi.songover.account.domain.exception.AccountNotFoundException;
import io.github.kosmaliczi.songover.account.domain.repository.AccountRepository;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public AccountResponse getProfile(CurrentUser currentUser) {
        return accountRepository.findById(currentUser.accountId())
                .map(account -> accountMapper.toResponse(account, currentUser.roles()))
                .orElseThrow(() -> new AccountNotFoundException(currentUser.accountId()));
    }
}
