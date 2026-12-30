package io.github.kosmaliczi.songover.catalog.artist.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistMembership;
import io.github.kosmaliczi.songover.catalog.album.domain.repository.AlbumRepository;
import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistHasPublishedTracksException;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.Artist;
import io.github.kosmaliczi.songover.catalog.artist.domain.repository.ArtistRepository;
import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaCleanup;
import io.github.kosmaliczi.songover.media.api.MediaOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class ArtistRemoval {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;
    private final ArtistMembership artistMembership;
    private final MediaCleanup mediaCleanup;
    private final AuditLog auditLog;

    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteOrDeactivate(CurrentUser currentUser, Artist artist) {
        UUID artistId = artist.getId();
        List<Track> tracks = trackRepository.findAllWithLockByArtistIdOrderById(artistId);
        if (tracks.stream().anyMatch(Track::isPublished)) {
            throw new ArtistHasPublishedTracksException(artistId);
        }
        if (tracks.stream().anyMatch(Track::hasModerationOrPublicationHistory)) {
            deactivate(currentUser, artist);
        } else {
            delete(currentUser, artist, tracks);
        }
    }

    private void deactivate(CurrentUser currentUser, Artist artist) {
        if (artist.isActive()) {
            artist.deactivate();
            auditLog.record(currentUser, AuditAction.ARTIST_DEACTIVATED, artist.getId(), artist.getId());
        }
    }

    private void delete(CurrentUser currentUser, Artist artist, List<Track> tracks) {
        UUID artistId = artist.getId();
        tracks.forEach(Track::ensureCanBeDeleted);
        for (Track track : tracks) {
            trackRepository.delete(track);
            mediaCleanup.discardMedia(MediaOwner.catalogTrack(track.getId()));
            auditLog.record(currentUser, AuditAction.TRACK_DELETED, artistId, track.getId());
        }
        trackRepository.flush();
        albumRepository.findAllByArtistId(artistId).forEach(album -> {
            albumRepository.delete(album);
            auditLog.record(currentUser, AuditAction.ALBUM_DELETED, artistId, album.getId());
        });
        artistMembership.removeArtist(artistId);
        artistRepository.delete(artist);
        auditLog.record(currentUser, AuditAction.ARTIST_DELETED, artistId, artistId);
    }
}
