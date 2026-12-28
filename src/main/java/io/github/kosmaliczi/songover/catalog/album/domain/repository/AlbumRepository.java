package io.github.kosmaliczi.songover.catalog.album.domain.repository;

import io.github.kosmaliczi.songover.catalog.album.domain.model.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AlbumRepository extends JpaRepository<Album, UUID> {

    @EntityGraph(attributePaths = "artist")
    Page<Album> findAllBy(Pageable pageable);

    @EntityGraph(attributePaths = "artist")
    Page<Album> findAllByArtistId(UUID artistId, Pageable pageable);
}
