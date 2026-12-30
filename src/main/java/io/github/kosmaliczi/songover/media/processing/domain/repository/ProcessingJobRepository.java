package io.github.kosmaliczi.songover.media.processing.domain.repository;

import io.github.kosmaliczi.songover.media.processing.domain.model.ProcessingJob;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface ProcessingJobRepository extends JpaRepository<ProcessingJob, UUID> {

    @Query(nativeQuery = true, value = """
            SELECT * FROM media.processing_job
            WHERE available_at <= :now
            ORDER BY available_at
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """)
    Optional<ProcessingJob> findNextAvailable(Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ProcessingJob> findWithLockByUploadId(UUID uploadId);

    @Modifying
    @Query("""
            update ProcessingJob j set j.availableAt = :availableAt
            where j.uploadId = :uploadId and j.version = :version
            """)
    void extendLease(UUID uploadId, Long version, Instant availableAt);

    @Modifying
    @Query("""
            delete from ProcessingJob j
            where j.uploadId in (select u.id from Upload u where u.asset.id = :assetId)
            """)
    void deleteAllByAssetId(UUID assetId);
}
