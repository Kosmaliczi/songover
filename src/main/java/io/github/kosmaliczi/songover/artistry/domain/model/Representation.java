package io.github.kosmaliczi.songover.artistry.domain.model;

import io.github.kosmaliczi.songover.artistry.domain.exception.InvalidRepresentationStatusException;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "representation", schema = "artistry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Representation {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID artistId;

    @Column(nullable = false, updatable = false)
    private UUID managerAccountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RepresentationStatus status;

    @Column(nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal revenueSharePercent;

    @Column(nullable = false, updatable = false)
    private Instant invitedAt;

    private Instant startedAt;

    private Instant endedAt;

    @Version
    private Long version;

    public Representation(UUID artistId, UUID managerAccountId, BigDecimal revenueSharePercent) {
        this.artistId = artistId;
        this.managerAccountId = managerAccountId;
        this.revenueSharePercent = revenueSharePercent;
        this.status = RepresentationStatus.PENDING;
        this.invitedAt = Instant.now();
    }

    public void accept() {
        changeStatus(RepresentationStatus.ACTIVE);
        this.startedAt = Instant.now();
    }

    public void reject() {
        changeStatus(RepresentationStatus.REJECTED);
        this.endedAt = Instant.now();
    }

    public void end() {
        changeStatus(RepresentationStatus.ENDED);
        this.endedAt = Instant.now();
    }

    public boolean isActive() {
        return status == RepresentationStatus.ACTIVE;
    }

    public boolean isManagedBy(UUID accountId) {
        return managerAccountId.equals(accountId);
    }

    private void changeStatus(RepresentationStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidRepresentationStatusException(id, status, target);
        }
        this.status = target;
    }
}
