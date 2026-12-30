package io.github.kosmaliczi.songover.moderation.audit.application;

import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.moderation.audit.domain.model.AuditLogEntry;
import io.github.kosmaliczi.songover.moderation.audit.domain.repository.AuditLogEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class AuditLogService implements AuditLog {

    private final AuditLogEntryRepository auditLogEntryRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(CurrentUser actor, AuditAction action, UUID artistId, UUID targetId) {
        auditLogEntryRepository.save(new AuditLogEntry(actor.accountId(), artistId, action, targetId));
    }
}
