package io.github.kosmaliczi.songover.account.application;

import io.github.kosmaliczi.songover.account.directory.AccountDirectory;
import io.github.kosmaliczi.songover.account.domain.repository.AccountNameRepository;
import io.github.kosmaliczi.songover.account.domain.repository.AccountNameRepository.AccountName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AccountDirectoryService implements AccountDirectory {

    private final AccountNameRepository accountNameRepository;

    @Override
    public Map<UUID, String> findDisplayNames(Collection<UUID> accountIds) {
        return accountNameRepository.findAllByIdIn(accountIds).stream()
                .collect(Collectors.toMap(AccountName::id, AccountName::displayName));
    }
}
