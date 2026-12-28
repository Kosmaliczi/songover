package io.github.kosmaliczi.songover.account.api.dto;

import io.github.kosmaliczi.songover.account.domain.model.AccountRole;
import jakarta.validation.constraints.NotNull;

public record RoleRequestRequest(
        @NotNull(message = "Role is required")
        AccountRole role
) {
}
