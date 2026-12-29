package io.github.kosmaliczi.songover.catalog.artist.domain.model;

import io.github.kosmaliczi.songover.catalog.artist.domain.exception.ArtistInactiveException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artist", schema = "catalog")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Artist {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Setter
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Setter
    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ArtistStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    public Artist(String name, String description) {
        this.name = name;
        this.description = description;
        this.status = ArtistStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public boolean isActive() {
        return status == ArtistStatus.ACTIVE;
    }

    public void ensureActive() {
        if (!isActive()) {
            throw new ArtistInactiveException(id);
        }
    }

    public void deactivate() {
        this.status = ArtistStatus.INACTIVE;
    }

    public void activate() {
        this.status = ArtistStatus.ACTIVE;
    }
}
