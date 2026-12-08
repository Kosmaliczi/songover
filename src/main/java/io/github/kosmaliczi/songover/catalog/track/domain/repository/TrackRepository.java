package io.github.kosmaliczi.songover.catalog.track.domain.repository;

import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrackRepository extends JpaRepository<Track, UUID> {

    @Override
    @EntityGraph(attributePaths = "artist")
    List<Track> findAll();

    @EntityGraph(attributePaths = "artist")
    List<Track> findAllByArtistId(UUID artistId);

    @EntityGraph(attributePaths = {"artist", "album"})
    List<Track> findAllByAlbumIdOrderByTrackNumberAsc(UUID albumId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Track> findWithLockById(UUID id);

    List<Track> findAllByStatusAndProcessingStartedAtBefore(TrackStatus status, Instant startedBefore);

    boolean existsByAlbumIdAndTrackNumberAndIdNot(UUID albumId, Integer trackNumber, UUID trackId);
}
