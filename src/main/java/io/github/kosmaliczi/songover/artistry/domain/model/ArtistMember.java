package io.github.kosmaliczi.songover.artistry.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artist_member", schema = "artistry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ArtistMember {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID artistId;

    @Column(nullable = false, updatable = false)
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ArtistMemberRole role;

    @Column(nullable = false, updatable = false)
    private Instant joinedAt;

    public ArtistMember(UUID artistId, UUID accountId, ArtistMemberRole role) {
        this.artistId = artistId;
        this.accountId = accountId;
        this.role = role;
        this.joinedAt = Instant.now();
    }
}
