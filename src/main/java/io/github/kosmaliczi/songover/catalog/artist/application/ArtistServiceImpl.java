package io.github.kosmaliczi.songover.catalog.artist.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistAccess;
import io.github.kosmaliczi.songover.artistry.access.ArtistMembership;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistPatchRequest;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistRequest;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistResponse;
import io.github.kosmaliczi.songover.catalog.artist.api.mapper.ArtistMapper;
import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistAlreadyExistsException;
import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistNotFoundException;
import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistRoleRequiredException;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.Artist;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.ArtistStatus;
import io.github.kosmaliczi.songover.catalog.artist.domain.repository.ArtistRepository;
import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.common.security.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ArtistServiceImpl implements ArtistService {

    private static final Sort BY_NAME = Sort.by("name");

    private final ArtistRepository artistRepository;
    private final ArtistMapper artistMapper;
    private final ArtistAccess artistAccess;
    private final ArtistMembership artistMembership;
    private final ArtistRemoval artistRemoval;
    private final AuditLog auditLog;

    @Override
    public Page<ArtistResponse> getArtists(PageQuery pageQuery) {
        return artistRepository.findAllByStatus(ArtistStatus.ACTIVE, pageQuery.sortedBy(BY_NAME))
                .map(artistMapper::toResponse);
    }

    @Override
    public Page<ArtistResponse> getManagedArtists(CurrentUser currentUser, PageQuery pageQuery) {
        return artistRepository.findAllByIdIn(artistAccess.managedArtistIds(currentUser), pageQuery.sortedBy(BY_NAME))
                .map(artistMapper::toResponse);
    }

    @Override
    public ArtistResponse getArtistById(UUID artistId) {
        return artistRepository.findById(artistId)
                .filter(Artist::isActive)
                .map(artistMapper::toResponse)
                .orElseThrow(() -> new ArtistNotFoundException(artistId));
    }

    @Override
    @Transactional
    public ArtistResponse addArtist(CurrentUser currentUser, ArtistRequest request) {
        if (!currentUser.hasRole(UserRole.ARTIST)) {
            throw new ArtistRoleRequiredException();
        }
        if (artistRepository.existsByName(request.name())) {
            throw new ArtistAlreadyExistsException(request.name());
        }
        Artist artist = artistRepository.save(artistMapper.toEntity(request));
        artistMembership.addOwner(artist.getId(), currentUser.accountId());
        auditLog.record(currentUser, AuditAction.ARTIST_CREATED, artist.getId(), artist.getId());
        return artistMapper.toResponse(artist);
    }

    @Override
    @Transactional
    public ArtistResponse patchArtistById(CurrentUser currentUser, ArtistPatchRequest request, UUID artistId) {
        Artist artist = findArtist(artistId);
        artistAccess.ensureCanManage(currentUser, artistId);
        if (isNameTaken(request.name(), artist)) {
            throw new ArtistAlreadyExistsException(request.name());
        }
        artistMapper.updateFromPatch(request, artist);
        auditLog.record(currentUser, AuditAction.ARTIST_UPDATED, artistId, artistId);
        return artistMapper.toResponse(artist);
    }

    @Override
    @Transactional
    public void deleteArtistById(CurrentUser currentUser, UUID artistId) {
        Artist artist = findArtistForUpdate(artistId);
        artistAccess.ensureOwner(currentUser, artistId);
        artistRemoval.deleteOrDeactivate(currentUser, artist);
    }

    @Override
    @Transactional
    public ArtistResponse activateArtist(CurrentUser currentUser, UUID artistId) {
        Artist artist = findArtistForUpdate(artistId);
        artistAccess.ensureOwner(currentUser, artistId);
        if (!artist.isActive()) {
            artist.activate();
            auditLog.record(currentUser, AuditAction.ARTIST_ACTIVATED, artistId, artistId);
        }
        return artistMapper.toResponse(artist);
    }

    private Artist findArtistForUpdate(UUID artistId) {
        return artistRepository.findWithLockById(artistId)
                .orElseThrow(() -> new ArtistNotFoundException(artistId));
    }

    private Artist findArtist(UUID artistId) {
        return artistRepository.findById(artistId)
                .orElseThrow(() -> new ArtistNotFoundException(artistId));
    }

    private boolean isNameTaken(String newName, Artist artist) {
        return newName != null
                && !newName.equals(artist.getName())
                && artistRepository.existsByName(newName);
    }
}
