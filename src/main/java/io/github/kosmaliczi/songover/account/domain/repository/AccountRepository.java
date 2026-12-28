package io.github.kosmaliczi.songover.account.domain.repository;

import io.github.kosmaliczi.songover.account.domain.model.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    @EntityGraph(attributePaths = "roleGrants")
    Optional<Account> findByIdpSubject(String idpSubject);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.idpSubject = :idpSubject")
    Optional<Account> findByIdpSubjectForUpdate(String idpSubject);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findWithLockById(UUID id);

    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO account.account (id, idp_subject, display_name, email, status, created_at)
            VALUES (uuidv7(), :#{#account.idpSubject}, :#{#account.displayName}, :#{#account.email},
                    :#{#account.status.name()}, :#{#account.createdAt})
            ON CONFLICT (idp_subject) DO NOTHING
            """)
    int insertIfAbsent(Account account);
}
