package io.github.kosmaliczi.songover.catalog.album.domain.repository;

import io.github.kosmaliczi.songover.catalog.album.domain.model.Album;
import io.github.kosmaliczi.songover.catalog.artist.domain.model.ArtistStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AlbumRepository extends JpaRepository<Album, UUID> {

    @EntityGraph(attributePaths = "artist")
    Page<Album> findAllByArtistStatus(ArtistStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "artist")
    Page<Album> findAllByArtistIdAndArtistStatus(UUID artistId, ArtistStatus status, Pageable pageable);

    List<Album> findAllByArtistId(UUID artistId);
}
