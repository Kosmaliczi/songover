package io.github.kosmaliczi.songover.moderation.audit.domain.repository;

import io.github.kosmaliczi.songover.moderation.audit.domain.model.AuditLogEntry;
import org.springframework.data.repository.Repository;

import java.util.UUID;

public interface AuditLogEntryRepository extends Repository<AuditLogEntry, UUID> {

    AuditLogEntry save(AuditLogEntry entry);
}
