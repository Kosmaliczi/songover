package io.github.kosmaliczi.songover.catalog.track.domain.repository;

import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrackRepository extends JpaRepository<Track, UUID> {

    @EntityGraph(attributePaths = {"artist", "album"})
    Page<Track> findAllByStatus(TrackStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"artist", "album"})
    Page<Track> findAllByArtistId(UUID artistId, Pageable pageable);

    @EntityGraph(attributePaths = {"artist", "album"})
    Page<Track> findAllByArtistIdAndStatus(UUID artistId, TrackStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"artist", "album"})
    Page<Track> findAllByAlbumIdAndStatus(UUID albumId, TrackStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Track> findWithLockById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Track> findAllWithLockByArtistIdOrderById(UUID artistId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Track> findAllWithLockByAlbumIdOrderById(UUID albumId);

    List<Track> findAllByStatusAndProcessingStartedAtBefore(TrackStatus status, Instant startedBefore);

    boolean existsByAlbumIdAndTrackNumberAndIdNot(UUID albumId, Integer trackNumber, UUID trackId);
}
