package io.github.kosmaliczi.songover.media.upload.domain.repository;

import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UploadRepository extends JpaRepository<Upload, UUID> {

    @EntityGraph(attributePaths = "asset")
    Optional<Upload> findWithAssetById(UUID id);

    List<Upload> findAllByAssetIdAndUploadedAtBefore(UUID assetId, Instant uploadedAt);

    void deleteAllByAssetId(UUID assetId);
}
