package io.github.kosmaliczi.songover.account.events;

import io.github.kosmaliczi.songover.common.security.UserRole;

import java.util.UUID;

public record RoleGranted(UUID accountId, UserRole role) {
}
