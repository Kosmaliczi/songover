package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistAccess;
import io.github.kosmaliczi.songover.catalog.album.domain.exception.AlbumNotFoundException;
import io.github.kosmaliczi.songover.catalog.album.domain.model.Album;
import io.github.kosmaliczi.songover.catalog.album.domain.repository.AlbumRepository;
import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistNotFoundException;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.Artist;
import io.github.kosmaliczi.songover.catalog.artist.domain.repository.ArtistRepository;
import io.github.kosmaliczi.songover.catalog.events.TrackBlocked;
import io.github.kosmaliczi.songover.catalog.events.TrackPublished;
import io.github.kosmaliczi.songover.catalog.events.TrackUnpublished;
import io.github.kosmaliczi.songover.catalog.track.api.dto.PublicTrackResponse;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackAlbumRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackPatchRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackResponse;
import io.github.kosmaliczi.songover.catalog.track.api.mapper.TrackMapper;
import io.github.kosmaliczi.songover.catalog.track.domain.exception.TrackNotFoundException;
import io.github.kosmaliczi.songover.catalog.track.domain.exception.TrackNumberTakenException;
import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.media.api.MediaCleanup;
import io.github.kosmaliczi.songover.media.api.MediaOwner;
import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class TrackServiceImpl implements TrackService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");
    private static final Sort BY_TRACK_NUMBER = Sort.by("trackNumber");

    private final TrackRepository trackRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackMapper trackMapper;
    private final MediaCleanup mediaCleanup;
    private final ArtistAccess artistAccess;
    private final AuditLog auditLog;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Page<PublicTrackResponse> getPublishedTracks(UUID artistId, UUID albumId, PageQuery pageQuery) {
        Page<Track> tracks;
        if (albumId != null) {
            tracks = trackRepository.findAllByAlbumIdAndStatus(
                    albumId, TrackStatus.PUBLISHED, pageQuery.sortedBy(BY_TRACK_NUMBER));
        } else if (artistId != null) {
            tracks = trackRepository.findAllByArtistIdAndStatus(
                    artistId, TrackStatus.PUBLISHED, pageQuery.sortedBy(NEWEST_FIRST));
        } else {
            tracks = trackRepository.findAllByStatus(TrackStatus.PUBLISHED, pageQuery.sortedBy(NEWEST_FIRST));
        }
        return tracks.map(trackMapper::toPublicResponse);
    }

    @Override
    public PublicTrackResponse getPublishedTrackById(UUID trackId) {
        Track track = findTrack(trackId);
        if (!track.isPublished()) {
            throw new TrackNotFoundException(trackId);
        }
        return trackMapper.toPublicResponse(track);
    }

    @Override
    public Page<TrackResponse> getManagedTracks(CurrentUser currentUser, UUID artistId, TrackStatus status,
                                                PageQuery pageQuery) {
        if (!artistRepository.existsById(artistId)) {
            throw new ArtistNotFoundException(artistId);
        }
        artistAccess.ensureCanManage(currentUser, artistId);
        Pageable pageable = pageQuery.sortedBy(NEWEST_FIRST);
        Page<Track> tracks = status == null
                ? trackRepository.findAllByArtistId(artistId, pageable)
                : trackRepository.findAllByArtistIdAndStatus(artistId, status, pageable);
        return tracks.map(trackMapper::toResponse);
    }

    @Override
    public TrackResponse getManagedTrackById(CurrentUser currentUser, UUID trackId) {
        return trackMapper.toResponse(findManagedTrack(currentUser, trackId));
    }

    @Override
    @Transactional
    public TrackResponse addTrack(CurrentUser currentUser, TrackRequest request) {
        Artist artist = artistRepository.findWithLockById(request.artistId())
                .orElseThrow(() -> new ArtistNotFoundException(request.artistId()));
        artistAccess.ensureCanManage(currentUser, artist.getId());
        artist.ensureActive();
        Track track = trackRepository.save(new Track(request.title(), request.explicit(), artist));
        audit(currentUser, AuditAction.TRACK_CREATED, track);
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public TrackResponse patchTrackById(CurrentUser currentUser, TrackPatchRequest request, UUID trackId) {
        Track track = findManagedTrack(currentUser, trackId);
        trackMapper.updateFromPatch(request, track);
        audit(currentUser, AuditAction.TRACK_UPDATED, track);
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public void deleteTrackById(CurrentUser currentUser, UUID trackId) {
        Track track = findTrackForUpdate(trackId);
        ensureCanManage(currentUser, track);
        track.ensureCanBeDeleted();
        trackRepository.delete(track);
        mediaCleanup.discardMedia(MediaOwner.catalogTrack(trackId));
        audit(currentUser, AuditAction.TRACK_DELETED, track);
    }

    @Override
    @Transactional
    public TrackResponse publishTrack(CurrentUser currentUser, UUID trackId) {
        Track track = findManagedTrack(currentUser, trackId);
        artistRepository.findWithLockById(track.getArtist().getId())
                .ifPresent(Artist::ensureActive);
        track.publish();
        audit(currentUser, AuditAction.TRACK_PUBLISHED, track);
        eventPublisher.publishEvent(new TrackPublished(trackId, track.getArtist().getId()));
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public TrackResponse unpublishTrack(CurrentUser currentUser, UUID trackId) {
        Track track = findManagedTrack(currentUser, trackId);
        track.unpublish();
        audit(currentUser, AuditAction.TRACK_UNPUBLISHED, track);
        eventPublisher.publishEvent(new TrackUnpublished(trackId, track.getArtist().getId()));
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public TrackResponse blockTrack(CurrentUser currentUser, UUID trackId) {
        Track track = findTrackForUpdate(trackId);
        track.block();
        audit(currentUser, AuditAction.TRACK_BLOCKED, track);
        eventPublisher.publishEvent(new TrackBlocked(trackId, track.getArtist().getId()));
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public TrackResponse unblockTrack(CurrentUser currentUser, UUID trackId) {
        Track track = findTrackForUpdate(trackId);
        track.unblock();
        audit(currentUser, AuditAction.TRACK_UNBLOCKED, track);
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public TrackResponse assignTrackToAlbum(CurrentUser currentUser, UUID trackId, TrackAlbumRequest request) {
        Track track = findManagedTrack(currentUser, trackId);
        Album album = albumRepository.findById(request.albumId())
                .orElseThrow(() -> new AlbumNotFoundException(request.albumId()));
        if (trackRepository.existsByAlbumIdAndTrackNumberAndIdNot(album.getId(), request.trackNumber(), trackId)) {
            throw new TrackNumberTakenException(album.getId(), request.trackNumber());
        }
        track.assignToAlbum(album, request.trackNumber());
        audit(currentUser, AuditAction.TRACK_ADDED_TO_ALBUM, track);
        return trackMapper.toResponse(track);
    }

    @Override
    @Transactional
    public void removeTrackFromAlbum(CurrentUser currentUser, UUID trackId) {
        Track track = findManagedTrack(currentUser, trackId);
        track.removeFromAlbum();
        audit(currentUser, AuditAction.TRACK_REMOVED_FROM_ALBUM, track);
    }

    private Track findManagedTrack(CurrentUser currentUser, UUID trackId) {
        Track track = findTrack(trackId);
        ensureCanManage(currentUser, track);
        return track;
    }

    private void ensureCanManage(CurrentUser currentUser, Track track) {
        UUID artistId = track.getArtist().getId();
        if (track.isPublished()) {
            artistAccess.ensureCanManage(currentUser, artistId);
        } else if (!artistAccess.canManage(currentUser, artistId)) {
            throw new TrackNotFoundException(track.getId());
        }
    }

    private void audit(CurrentUser currentUser, AuditAction action, Track track) {
        auditLog.record(currentUser, action, track.getArtist().getId(), track.getId());
    }

    private Track findTrackForUpdate(UUID trackId) {
        return trackRepository.findWithLockById(trackId)
                .orElseThrow(() -> new TrackNotFoundException(trackId));
    }

    private Track findTrack(UUID trackId) {
        return trackRepository.findById(trackId)
                .orElseThrow(() -> new TrackNotFoundException(trackId));
    }
}