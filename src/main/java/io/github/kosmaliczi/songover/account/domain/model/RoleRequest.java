package io.github.kosmaliczi.songover.account.domain.model;

import io.github.kosmaliczi.songover.account.domain.exception.RoleRequestAlreadyDecidedException;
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
@Table(name = "role_request", schema = "account")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoleRequest {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, updatable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private AccountRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoleRequestStatus status;

    @Column(nullable = false, updatable = false)
    private Instant requestedAt;

    private Instant decidedAt;

    private UUID decidedBy;

    @Version
    private Long version;

    public RoleRequest(Account account, AccountRole role) {
        this.account = account;
        this.role = role;
        this.status = RoleRequestStatus.PENDING;
        this.requestedAt = Instant.now();
    }

    public void approve(UUID adminId) {
        decide(RoleRequestStatus.APPROVED, adminId);
    }

    public void reject(UUID adminId) {
        decide(RoleRequestStatus.REJECTED, adminId);
    }

    private void decide(RoleRequestStatus decision, UUID adminId) {
        if (status != RoleRequestStatus.PENDING) {
            throw new RoleRequestAlreadyDecidedException(id);
        }
        this.status = decision;
        this.decidedAt = Instant.now();
        this.decidedBy = adminId;
    }
}
