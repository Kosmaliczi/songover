package io.github.kosmaliczi.songover.media.asset.domain.repository;

import io.github.kosmaliczi.songover.media.asset.domain.model.Rendition;
import io.github.kosmaliczi.songover.media.asset.domain.model.RenditionKind;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RenditionRepository extends JpaRepository<Rendition, UUID> {

    Optional<Rendition> findByAssetIdAndKind(UUID assetId, RenditionKind kind);

    void deleteAllByAssetId(UUID assetId);
}
