package io.github.kosmaliczi.songover.account.application;

import io.github.kosmaliczi.songover.account.domain.model.Account;
import io.github.kosmaliczi.songover.account.domain.repository.AccountRepository;
import io.github.kosmaliczi.songover.account.events.AccountRegistered;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class AccountProvisioning {

    private final AccountRepository accountRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Account registerOrSync(String subject, String displayName, String email) {
        boolean registered = accountRepository.insertIfAbsent(new Account(subject, displayName, email)) == 1;
        Account account = accountRepository.findByIdpSubjectForUpdate(subject).orElseThrow();
        account.syncProfile(displayName, email);
        if (registered) {
            eventPublisher.publishEvent(new AccountRegistered(account.getId()));
        }
        return account;
    }
}
