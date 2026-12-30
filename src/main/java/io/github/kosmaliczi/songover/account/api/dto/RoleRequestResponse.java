package io.github.kosmaliczi.songover.account.api.dto;

import io.github.kosmaliczi.songover.account.domain.model.AccountRole;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequestStatus;

import java.time.Instant;
import java.util.UUID;

public record RoleRequestResponse(
        UUID id,
        UUID accountId,
        String displayName,
        AccountRole role,
        RoleRequestStatus status,
        Instant requestedAt,
        Instant decidedAt
) {
}
