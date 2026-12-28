package io.github.kosmaliczi.songover.common.security;

import java.util.Set;
import java.util.UUID;

public record CurrentUser(UUID accountId, Set<UserRole> roles) {

    public CurrentUser {
        roles = Set.copyOf(roles);
    }

    public boolean hasRole(UserRole role) {
        return roles.contains(role);
    }
}
