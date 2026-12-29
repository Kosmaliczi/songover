package io.github.kosmaliczi.songover.catalog.artist.domain.repository;

import io.github.kosmaliczi.songover.catalog.artist.domain.model.Artist;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.ArtistStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ArtistRepository extends JpaRepository<Artist, UUID> {

    boolean existsByName(String name);

    Page<Artist> findAllByStatus(ArtistStatus status, Pageable pageable);

    Page<Artist> findAllByIdIn(Collection<UUID> ids, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Artist> findWithLockById(UUID id);
}
