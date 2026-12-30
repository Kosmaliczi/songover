package io.github.kosmaliczi.songover.media.upload.domain.model;

import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UploadAlreadyCompletedException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "upload", schema = "media")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Upload {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false, updatable = false)
    private MediaAsset asset;

    @Column(nullable = false, unique = true, length = 500)
    private String objectKey;

    @Column(nullable = false, length = 100)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UploadStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant uploadedAt;

    @Column(nullable = false)
    private int processingAttempts;

    @Version
    private Long version;

    public Upload(MediaAsset asset, String objectKey, String contentType, long sizeBytes) {
        this.asset = asset;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.status = UploadStatus.PENDING_UPLOAD;
        this.createdAt = Instant.now();
    }

    public void markAsUploaded() {
        if (status != UploadStatus.PENDING_UPLOAD) {
            throw new UploadAlreadyCompletedException(id);
        }
        this.status = UploadStatus.UPLOADED;
        this.uploadedAt = Instant.now();
    }

    public int registerProcessingAttempt() {
        return ++processingAttempts;
    }
}