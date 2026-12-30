package io.github.kosmaliczi.songover.media.asset.domain.model;

import io.github.kosmaliczi.songover.media.api.MediaOwner;
import io.github.kosmaliczi.songover.media.api.MediaOwnerType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "asset", schema = "media")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MediaAsset {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 30)
    private MediaOwnerType ownerType;

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, unique = true, updatable = false, length = 200)
    private String storagePrefix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MediaAssetStatus status;

    @Column(precision = 5, scale = 2)
    private BigDecimal loudnessLufs;

    @Column(precision = 5, scale = 2)
    private BigDecimal truePeakDbtp;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    public MediaOwner owner() {
        return new MediaOwner(ownerType, ownerId);
    }

    public String newOriginalKey() {
        return storagePrefix + "original/" + UUID.randomUUID();
    }

    public String streamKey(UUID uploadId) {
        return storagePrefix + "stream/" + uploadId + ".m4a";
    }

    public String waveformKey(UUID uploadId) {
        return storagePrefix + "waveform/" + uploadId + ".json";
    }

    public void updateLoudness(BigDecimal loudnessLufs, BigDecimal truePeakDbtp) {
        this.loudnessLufs = loudnessLufs;
        this.truePeakDbtp = truePeakDbtp;
    }

    public void markAsProcessing() {
        this.status = MediaAssetStatus.PROCESSING;
    }

    public void markAsReady() {
        this.status = MediaAssetStatus.READY;
    }

    public void markAsFailed() {
        this.status = MediaAssetStatus.FAILED;
    }
}
