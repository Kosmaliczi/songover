package io.github.kosmaliczi.songover.account.domain.model;

import io.github.kosmaliczi.songover.account.domain.exception.RoleAlreadyGrantedException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "account", schema = "account")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {

    public static final int MAX_DISPLAY_NAME_LENGTH = 100;

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Column(nullable = false, unique = true, updatable = false)
    private String idpSubject;

    @Column(nullable = false, length = MAX_DISPLAY_NAME_LENGTH)
    private String displayName;

    @Column(length = 320)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Getter(AccessLevel.NONE)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_role", schema = "account", joinColumns = @JoinColumn(name = "account_id"))
    private Set<RoleGrant> roleGrants = new HashSet<>();

    @Version
    private Long version;

    public Account(String idpSubject, String displayName, String email) {
        this.idpSubject = idpSubject;
        this.displayName = displayName;
        this.email = email;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public void syncProfile(String displayName, String email) {
        this.displayName = displayName;
        this.email = email;
    }

    public boolean hasProfile(String displayName, String email) {
        return Objects.equals(this.displayName, displayName) && Objects.equals(this.email, email);
    }

    public boolean isBlocked() {
        return status == AccountStatus.BLOCKED;
    }

    public boolean hasRole(AccountRole role) {
        return roles().contains(role);
    }

    public void grantRole(AccountRole role, UUID grantedBy) {
        if (hasRole(role)) {
            throw new RoleAlreadyGrantedException(id, role);
        }
        roleGrants.add(new RoleGrant(role, grantedBy));
    }

    public Set<AccountRole> roles() {
        Set<AccountRole> roles = EnumSet.noneOf(AccountRole.class);
        roleGrants.forEach(grant -> roles.add(grant.getRole()));
        return roles;
    }
}
