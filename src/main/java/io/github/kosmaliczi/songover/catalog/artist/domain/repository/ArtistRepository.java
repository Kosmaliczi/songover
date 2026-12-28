package io.github.kosmaliczi.songover.catalog.artist.domain.repository;

import io.github.kosmaliczi.songover.catalog.artist.domain.model.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface ArtistRepository extends JpaRepository<Artist, UUID> {

    boolean existsByName(String name);

    Page<Artist> findAllByIdIn(Collection<UUID> ids, Pageable pageable);
}
