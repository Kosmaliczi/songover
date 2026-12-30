package io.github.kosmaliczi.songover.media.asset.domain.repository;

import io.github.kosmaliczi.songover.media.api.MediaOwnerType;
import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {

    Optional<MediaAsset> findByOwnerTypeAndOwnerId(MediaOwnerType ownerType, UUID ownerId);

    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO media.asset (id, owner_type, owner_id, storage_prefix, status, created_at)
            VALUES (uuidv7(), :ownerType, :ownerId, :storagePrefix, 'PENDING', now())
            ON CONFLICT (owner_type, owner_id) DO NOTHING
            """)
    void insertIfAbsent(String ownerType, UUID ownerId, String storagePrefix);
}
