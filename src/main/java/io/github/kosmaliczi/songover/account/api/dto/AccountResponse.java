package io.github.kosmaliczi.songover.account.api.dto;

import io.github.kosmaliczi.songover.common.security.UserRole;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String displayName,
        String email,
        Set<UserRole> roles,
        Instant createdAt
) {
}
