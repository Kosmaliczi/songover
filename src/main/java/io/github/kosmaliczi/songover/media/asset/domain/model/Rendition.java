package io.github.kosmaliczi.songover.media.asset.domain.model;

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
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rendition", schema = "media")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Rendition {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID assetId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 30)
    private RenditionKind kind;

    @Column(nullable = false, unique = true, length = 500)
    private String objectKey;

    @Column(nullable = false, length = 100)
    private String contentType;

    private Integer bitrateKbps;

    @Column(nullable = false)
    private long sizeBytes;

    @Column(nullable = false)
    private Instant createdAt;

    @Version
    private Long version;

    public Rendition(UUID assetId, RenditionKind kind) {
        this.assetId = assetId;
        this.kind = kind;
    }

    public void replaceFile(String objectKey, String contentType, Integer bitrateKbps, long sizeBytes) {
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.bitrateKbps = bitrateKbps;
        this.sizeBytes = sizeBytes;
        this.createdAt = Instant.now();
    }
}
