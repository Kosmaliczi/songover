package io.github.kosmaliczi.songover.artistry.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistAccess;
import io.github.kosmaliczi.songover.artistry.domain.model.ArtistMemberRole;
import io.github.kosmaliczi.songover.artistry.domain.model.RepresentationStatus;
import io.github.kosmaliczi.songover.artistry.domain.repository.ArtistMemberRepository;
import io.github.kosmaliczi.songover.artistry.domain.repository.RepresentationRepository;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.common.security.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ArtistAccessService implements ArtistAccess {

    private static final Set<RepresentationStatus> ACTIVE = Set.of(RepresentationStatus.ACTIVE);

    private final ArtistMemberRepository artistMemberRepository;
    private final RepresentationRepository representationRepository;

    @Override
    public boolean canManage(CurrentUser currentUser, UUID artistId) {
        return currentUser.hasRole(UserRole.ADMIN)
                || artistMemberRepository.existsByArtistIdAndAccountId(artistId, currentUser.accountId())
                || representationRepository.existsByArtistIdAndManagerAccountIdAndStatusIn(
                        artistId, currentUser.accountId(), ACTIVE);
    }

    @Override
    public boolean isOwner(CurrentUser currentUser, UUID artistId) {
        return currentUser.hasRole(UserRole.ADMIN)
                || artistMemberRepository.existsByArtistIdAndAccountIdAndRole(
                        artistId, currentUser.accountId(), ArtistMemberRole.OWNER);
    }

    @Override
    public Set<UUID> managedArtistIds(CurrentUser currentUser) {
        Set<UUID> artistIds = new HashSet<>(artistMemberRepository.findArtistIdsByAccountId(currentUser.accountId()));
        artistIds.addAll(representationRepository.findRepresentedArtistIds(currentUser.accountId()));
        return artistIds;
    }
}
