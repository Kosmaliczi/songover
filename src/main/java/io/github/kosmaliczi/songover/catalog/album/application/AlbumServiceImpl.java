package io.github.kosmaliczi.songover.catalog.album.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistAccess;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumPatchRequest;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumRequest;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumResponse;
import io.github.kosmaliczi.songover.catalog.album.api.mapper.AlbumMapper;
import io.github.kosmaliczi.songover.catalog.album.domain.exception.AlbumHasPublishedTracksException;
import io.github.kosmaliczi.songover.catalog.album.domain.exception.AlbumNotFoundException;
import io.github.kosmaliczi.songover.catalog.album.domain.model.Album;
import io.github.kosmaliczi.songover.catalog.album.domain.repository.AlbumRepository;
import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistNotFoundException;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.Artist;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.ArtistStatus;
import io.github.kosmaliczi.songover.catalog.artist.domain.repository.ArtistRepository;
import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AlbumServiceImpl implements AlbumService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final TrackRepository trackRepository;
    private final AlbumMapper albumMapper;
    private final ArtistAccess artistAccess;
    private final AuditLog auditLog;

    @Override
    public Page<AlbumResponse> getAlbums(UUID artistId, PageQuery pageQuery) {
        Pageable pageable = pageQuery.sortedBy(NEWEST_FIRST);
        Page<Album> albums = artistId == null
                ? albumRepository.findAllByArtistStatus(ArtistStatus.ACTIVE, pageable)
                : albumRepository.findAllByArtistIdAndArtistStatus(artistId, ArtistStatus.ACTIVE, pageable);
        return albums.map(albumMapper::toResponse);
    }

    @Override
    public AlbumResponse getAlbumById(UUID albumId) {
        return albumRepository.findById(albumId)
                .filter(album -> album.getArtist().isActive())
                .map(albumMapper::toResponse)
                .orElseThrow(() -> new AlbumNotFoundException(albumId));
    }

    @Override
    @Transactional
    public AlbumResponse addAlbum(CurrentUser currentUser, AlbumRequest request) {
        Artist artist = artistRepository.findWithLockById(request.artistId())
                .orElseThrow(() -> new ArtistNotFoundException(request.artistId()));
        artistAccess.ensureCanManage(currentUser, artist.getId());
        artist.ensureActive();
        Album album = albumRepository.save(new Album(request.title(), request.releaseDate(), artist));
        auditLog.record(currentUser, AuditAction.ALBUM_CREATED, artist.getId(), album.getId());
        return albumMapper.toResponse(album);
    }

    @Override
    @Transactional
    public AlbumResponse patchAlbumById(CurrentUser currentUser, AlbumPatchRequest request, UUID albumId) {
        Album album = findManagedAlbum(currentUser, albumId);
        albumMapper.updateFromPatch(request, album);
        auditLog.record(currentUser, AuditAction.ALBUM_UPDATED, album.getArtist().getId(), albumId);
        return albumMapper.toResponse(album);
    }

    @Override
    @Transactional
    public void deleteAlbumById(CurrentUser currentUser, UUID albumId) {
        Album album = findManagedAlbum(currentUser, albumId);
        List<Track> tracks = trackRepository.findAllWithLockByAlbumIdOrderById(albumId);
        if (tracks.stream().anyMatch(Track::isPublished)) {
            throw new AlbumHasPublishedTracksException(albumId);
        }
        tracks.forEach(Track::removeFromAlbum);
        albumRepository.delete(album);
        auditLog.record(currentUser, AuditAction.ALBUM_DELETED, album.getArtist().getId(), albumId);
    }

    private Album findManagedAlbum(CurrentUser currentUser, UUID albumId) {
        Album album = findAlbum(albumId);
        artistAccess.ensureCanManage(currentUser, album.getArtist().getId());
        return album;
    }

    private Album findAlbum(UUID albumId) {
        return albumRepository.findById(albumId)
                .orElseThrow(() -> new AlbumNotFoundException(albumId));
    }
}