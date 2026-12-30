package io.github.kosmaliczi.songover.common.audit;

import io.github.kosmaliczi.songover.common.security.CurrentUser;

import java.util.UUID;

public interface AuditLog {

    void record(CurrentUser actor, AuditAction action, UUID artistId, UUID targetId);
}
