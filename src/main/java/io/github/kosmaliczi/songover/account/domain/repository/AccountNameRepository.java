package io.github.kosmaliczi.songover.account.domain.repository;

import io.github.kosmaliczi.songover.account.domain.model.Account;
import org.springframework.data.repository.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AccountNameRepository extends Repository<Account, UUID> {

    List<AccountName> findAllByIdIn(Collection<UUID> ids);

    record AccountName(UUID id, String displayName) {
    }
}
