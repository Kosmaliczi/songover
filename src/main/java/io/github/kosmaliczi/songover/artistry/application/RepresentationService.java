package io.github.kosmaliczi.songover.artistry.application;

import io.github.kosmaliczi.songover.account.directory.AccountDirectory;
import io.github.kosmaliczi.songover.artistry.access.ArtistAccess;
import io.github.kosmaliczi.songover.artistry.api.dto.RepresentationRequest;
import io.github.kosmaliczi.songover.artistry.api.dto.RepresentationResponse;
import io.github.kosmaliczi.songover.artistry.api.mapper.RepresentationMapper;
import io.github.kosmaliczi.songover.artistry.domain.exception.ArtistOwnerNotFoundException;
import io.github.kosmaliczi.songover.artistry.domain.exception.ManagerIsArtistMemberException;
import io.github.kosmaliczi.songover.artistry.domain.exception.ManagerRoleRequiredException;
import io.github.kosmaliczi.songover.artistry.domain.exception.RepresentationAlreadyOpenException;
import io.github.kosmaliczi.songover.artistry.domain.exception.RepresentationNotFoundException;
import io.github.kosmaliczi.songover.artistry.domain.exception.RevenueShareLimitExceededException;
import io.github.kosmaliczi.songover.artistry.domain.model.ArtistMemberRole;
import io.github.kosmaliczi.songover.artistry.domain.model.Representation;
import io.github.kosmaliczi.songover.artistry.domain.model.RepresentationStatus;
import io.github.kosmaliczi.songover.artistry.domain.repository.ArtistMemberRepository;
import io.github.kosmaliczi.songover.artistry.domain.repository.RepresentationRepository;
import io.github.kosmaliczi.songover.artistry.events.RepresentationEnded;
import io.github.kosmaliczi.songover.artistry.events.RepresentationStarted;
import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.common.security.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@EnableConfigurationProperties(RepresentationProperties.class)
public class RepresentationService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "invitedAt", "id");
    private static final Set<RepresentationStatus> OPEN =
            Set.of(RepresentationStatus.PENDING, RepresentationStatus.ACTIVE);

    private final RepresentationRepository representationRepository;
    private final ArtistMemberRepository artistMemberRepository;
    private final ArtistAccess artistAccess;
    private final AccountDirectory accountDirectory;
    private final RepresentationMapper representationMapper;
    private final RepresentationProperties representationProperties;
    private final AuditLog auditLog;
    private final ApplicationEventPublisher eventPublisher;

    public Page<RepresentationResponse> getOwnRepresentations(CurrentUser currentUser, RepresentationStatus status,
                                                              PageQuery pageQuery) {
        Pageable pageable = pageQuery.sortedBy(NEWEST_FIRST);
        return toResponses(status == null
                ? representationRepository.findAllByManagerAccountId(currentUser.accountId(), pageable)
                : representationRepository.findAllByManagerAccountIdAndStatus(
                        currentUser.accountId(), status, pageable));
    }

    public Page<RepresentationResponse> getArtistRepresentations(CurrentUser currentUser, UUID artistId,
                                                                 RepresentationStatus status, PageQuery pageQuery) {
        artistAccess.ensureOwner(currentUser, artistId);
        Pageable pageable = pageQuery.sortedBy(NEWEST_FIRST);
        return toResponses(status == null
                ? representationRepository.findAllByArtistId(artistId, pageable)
                : representationRepository.findAllByArtistIdAndStatus(artistId, status, pageable));
    }

    @Transactional
    public RepresentationResponse invite(CurrentUser currentUser, RepresentationRequest request) {
        if (!currentUser.hasRole(UserRole.MANAGER)) {
            throw new ManagerRoleRequiredException();
        }
        UUID artistId = request.artistId();
        if (!artistMemberRepository.existsByArtistIdAndRole(artistId, ArtistMemberRole.OWNER)) {
            throw new ArtistOwnerNotFoundException(artistId);
        }
        if (artistMemberRepository.existsByArtistIdAndAccountId(artistId, currentUser.accountId())) {
            throw new ManagerIsArtistMemberException(artistId);
        }
        if (representationRepository.existsByArtistIdAndManagerAccountIdAndStatusIn(
                artistId, currentUser.accountId(), OPEN)) {
            throw new RepresentationAlreadyOpenException(artistId);
        }
        verifyWithinLimit(artistId, request.revenueSharePercent());
        Representation representation = representationRepository.save(
                new Representation(artistId, currentUser.accountId(), request.revenueSharePercent()));
        audit(currentUser, AuditAction.REPRESENTATION_INVITED, representation);
        return toResponse(representation);
    }

    @Transactional
    public RepresentationResponse accept(CurrentUser currentUser, UUID representationId) {
        Representation representation = findForOwner(currentUser, representationId);
        UUID artistId = representation.getArtistId();
        artistMemberRepository.findAllWithLockByArtistIdAndRoleOrderById(artistId, ArtistMemberRole.OWNER);
        BigDecimal activeShare = representationRepository.sumActiveRevenueShare(artistId);
        representation.accept();
        verifyWithinLimit(artistId, activeShare.add(representation.getRevenueSharePercent()));
        audit(currentUser, AuditAction.REPRESENTATION_ACCEPTED, representation);
        eventPublisher.publishEvent(new RepresentationStarted(representation.getId(), artistId,
                representation.getManagerAccountId(), representation.getRevenueSharePercent(),
                representation.getStartedAt()));
        return toResponse(representation);
    }

    @Transactional
    public RepresentationResponse reject(CurrentUser currentUser, UUID representationId) {
        Representation representation = findForOwner(currentUser, representationId);
        representation.reject();
        audit(currentUser, AuditAction.REPRESENTATION_REJECTED, representation);
        return toResponse(representation);
    }

    @Transactional
    public RepresentationResponse end(CurrentUser currentUser, UUID representationId) {
        Representation representation = findForParticipant(currentUser, representationId);
        boolean wasActive = representation.isActive();
        representation.end();
        audit(currentUser, AuditAction.REPRESENTATION_ENDED, representation);
        if (wasActive) {
            eventPublisher.publishEvent(new RepresentationEnded(representation.getId(), representation.getArtistId(),
                    representation.getManagerAccountId(), representation.getEndedAt()));
        }
        return toResponse(representation);
    }

    private Representation findForOwner(CurrentUser currentUser, UUID representationId) {
        Representation representation = findForParticipant(currentUser, representationId);
        artistAccess.ensureOwner(currentUser, representation.getArtistId());
        return representation;
    }

    private Representation findForParticipant(CurrentUser currentUser, UUID representationId) {
        return representationRepository.findWithLockById(representationId)
                .filter(representation -> representation.isManagedBy(currentUser.accountId())
                        || artistAccess.isOwner(currentUser, representation.getArtistId()))
                .orElseThrow(() -> new RepresentationNotFoundException(representationId));
    }

    private void audit(CurrentUser currentUser, AuditAction action, Representation representation) {
        auditLog.record(currentUser, action, representation.getArtistId(), representation.getId());
    }

    private void verifyWithinLimit(UUID artistId, BigDecimal totalShare) {
        BigDecimal limit = representationProperties.maxTotalRevenueSharePercent();
        if (totalShare.compareTo(limit) > 0) {
            throw new RevenueShareLimitExceededException(artistId, limit);
        }
    }

    private RepresentationResponse toResponse(Representation representation) {
        UUID managerId = representation.getManagerAccountId();
        return representationMapper.toResponse(
                representation, accountDirectory.findDisplayNames(List.of(managerId)).get(managerId));
    }

    private Page<RepresentationResponse> toResponses(Page<Representation> representations) {
        Map<UUID, String> managerNames = accountDirectory.findDisplayNames(
                representations.map(Representation::getManagerAccountId).toSet());
        return representations.map(representation -> representationMapper.toResponse(
                representation, managerNames.get(representation.getManagerAccountId())));
    }
}
