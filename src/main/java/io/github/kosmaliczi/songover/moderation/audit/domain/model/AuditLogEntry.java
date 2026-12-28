package io.github.kosmaliczi.songover.moderation.audit.domain.model;

import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditTargetType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "audit_log", schema = "moderation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditLogEntry {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID actorAccountId;

    @Column(nullable = false, updatable = false)
    private UUID onBehalfOfArtistId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 50)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 30)
    private AuditTargetType targetType;

    @Column(nullable = false, updatable = false)
    private UUID targetId;

    @Column(nullable = false, updatable = false)
    private Instant occurredAt;

    public AuditLogEntry(UUID actorAccountId, UUID onBehalfOfArtistId, AuditAction action, UUID targetId) {
        this.actorAccountId = actorAccountId;
        this.onBehalfOfArtistId = onBehalfOfArtistId;
        this.action = action;
        this.targetType = action.getTargetType();
        this.targetId = targetId;
        this.occurredAt = Instant.now();
    }
}
