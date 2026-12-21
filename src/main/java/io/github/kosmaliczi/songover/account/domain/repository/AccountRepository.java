package io.github.kosmaliczi.songover.account.domain.repository;

import io.github.kosmaliczi.songover.account.domain.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    Optional<Account> findByIdpSubject(String idpSubject);
}
