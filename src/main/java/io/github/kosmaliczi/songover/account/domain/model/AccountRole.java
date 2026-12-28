package io.github.kosmaliczi.songover.account.domain.model;

import io.github.kosmaliczi.songover.common.security.UserRole;

public enum AccountRole {
    ARTIST,
    MANAGER;

    public UserRole toUserRole() {
        return switch (this) {
            case ARTIST -> UserRole.ARTIST;
            case MANAGER -> UserRole.MANAGER;
        };
    }
}
