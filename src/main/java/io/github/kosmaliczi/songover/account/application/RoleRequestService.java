package io.github.kosmaliczi.songover.account.application;

import io.github.kosmaliczi.songover.account.api.dto.RoleRequestRequest;
import io.github.kosmaliczi.songover.account.api.dto.RoleRequestResponse;
import io.github.kosmaliczi.songover.account.api.mapper.RoleRequestMapper;
import io.github.kosmaliczi.songover.account.domain.exception.AccountNotFoundException;
import io.github.kosmaliczi.songover.account.domain.exception.RoleAlreadyGrantedException;
import io.github.kosmaliczi.songover.account.domain.exception.RoleRequestAlreadyPendingException;
import io.github.kosmaliczi.songover.account.domain.exception.RoleRequestNotFoundException;
import io.github.kosmaliczi.songover.account.domain.model.Account;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequest;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequestStatus;
import io.github.kosmaliczi.songover.account.domain.repository.AccountRepository;
import io.github.kosmaliczi.songover.account.domain.repository.RoleRequestRepository;
import io.github.kosmaliczi.songover.account.events.RoleGranted;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleRequestService {

    private final RoleRequestRepository roleRequestRepository;
    private final AccountRepository accountRepository;
    private final RoleRequestMapper roleRequestMapper;
    private final ApplicationEventPublisher eventPublisher;

    public List<RoleRequestResponse> getOwnRequests(CurrentUser currentUser) {
        return roleRequestMapper.toResponseList(
                roleRequestRepository.findAllByAccountIdOrderByRequestedAtDesc(currentUser.accountId()));
    }

    public List<RoleRequestResponse> getRequests(RoleRequestStatus status) {
        List<RoleRequest> requests = status == null
                ? roleRequestRepository.findAllByOrderByRequestedAtAsc()
                : roleRequestRepository.findAllByStatusOrderByRequestedAtAsc(status);
        return roleRequestMapper.toResponseList(requests);
    }

    @Transactional
    public RoleRequestResponse submitRequest(CurrentUser currentUser, RoleRequestRequest request) {
        Account account = findAccountForUpdate(currentUser.accountId());
        if (account.hasRole(request.role())) {
            throw new RoleAlreadyGrantedException(account.getId(), request.role());
        }
        if (roleRequestRepository.existsByAccountIdAndRoleAndStatus(
                account.getId(), request.role(), RoleRequestStatus.PENDING)) {
            throw new RoleRequestAlreadyPendingException(account.getId(), request.role());
        }
        RoleRequest roleRequest = roleRequestRepository.save(new RoleRequest(account, request.role()));
        return roleRequestMapper.toResponse(roleRequest);
    }

    @Transactional
    public RoleRequestResponse approveRequest(CurrentUser admin, UUID requestId) {
        RoleRequest roleRequest = findRequestForUpdate(requestId);
        roleRequest.approve(admin.accountId());
        Account account = findAccountForUpdate(roleRequest.getAccount().getId());
        account.grantRole(roleRequest.getRole(), admin.accountId());
        eventPublisher.publishEvent(new RoleGranted(account.getId(), roleRequest.getRole().toUserRole()));
        log.info("Role {} granted to account {} by {}", roleRequest.getRole(), account.getId(), admin.accountId());
        return roleRequestMapper.toResponse(roleRequest);
    }

    @Transactional
    public RoleRequestResponse rejectRequest(CurrentUser admin, UUID requestId) {
        RoleRequest roleRequest = findRequestForUpdate(requestId);
        roleRequest.reject(admin.accountId());
        return roleRequestMapper.toResponse(roleRequest);
    }

    private RoleRequest findRequestForUpdate(UUID requestId) {
        return roleRequestRepository.findWithLockById(requestId)
                .orElseThrow(() -> new RoleRequestNotFoundException(requestId));
    }

    private Account findAccountForUpdate(UUID accountId) {
        return accountRepository.findWithLockById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
