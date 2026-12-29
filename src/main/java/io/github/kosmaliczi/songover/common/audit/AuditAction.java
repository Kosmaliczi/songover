package io.github.kosmaliczi.songover.common.audit;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuditAction {
    ARTIST_CREATED(AuditTargetType.ARTIST),
    ARTIST_UPDATED(AuditTargetType.ARTIST),
    ARTIST_DELETED(AuditTargetType.ARTIST),
    ARTIST_DEACTIVATED(AuditTargetType.ARTIST),
    ARTIST_ACTIVATED(AuditTargetType.ARTIST),
    ALBUM_CREATED(AuditTargetType.ALBUM),
    ALBUM_UPDATED(AuditTargetType.ALBUM),
    ALBUM_DELETED(AuditTargetType.ALBUM),
    TRACK_CREATED(AuditTargetType.TRACK),
    TRACK_UPDATED(AuditTargetType.TRACK),
    TRACK_DELETED(AuditTargetType.TRACK),
    TRACK_AUDIO_UPLOADED(AuditTargetType.TRACK),
    TRACK_ADDED_TO_ALBUM(AuditTargetType.TRACK),
    TRACK_REMOVED_FROM_ALBUM(AuditTargetType.TRACK),
    TRACK_PUBLISHED(AuditTargetType.TRACK),
    TRACK_UNPUBLISHED(AuditTargetType.TRACK),
    TRACK_BLOCKED(AuditTargetType.TRACK),
    TRACK_UNBLOCKED(AuditTargetType.TRACK),
    REPRESENTATION_INVITED(AuditTargetType.REPRESENTATION),
    REPRESENTATION_ACCEPTED(AuditTargetType.REPRESENTATION),
    REPRESENTATION_REJECTED(AuditTargetType.REPRESENTATION),
    REPRESENTATION_ENDED(AuditTargetType.REPRESENTATION);

    private final AuditTargetType targetType;
}
