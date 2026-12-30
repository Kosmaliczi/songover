package io.github.kosmaliczi.songover.account.domain.repository;

import io.github.kosmaliczi.songover.account.domain.model.AccountRole;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequest;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRequestRepository extends JpaRepository<RoleRequest, UUID> {

    boolean existsByAccountIdAndRoleAndStatus(UUID accountId, AccountRole role, RoleRequestStatus status);

    @EntityGraph(attributePaths = "account.roleGrants")
    List<RoleRequest> findAllByAccountIdOrderByRequestedAtDesc(UUID accountId);

    @EntityGraph(attributePaths = "account.roleGrants")
    List<RoleRequest> findAllByOrderByRequestedAtAsc();

    @EntityGraph(attributePaths = "account.roleGrants")
    List<RoleRequest> findAllByStatusOrderByRequestedAtAsc(RoleRequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RoleRequest> findWithLockById(UUID id);
}
