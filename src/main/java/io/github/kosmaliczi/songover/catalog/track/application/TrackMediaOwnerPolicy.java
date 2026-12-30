package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistAccess;
import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.common.audit.AuditAction;
import io.github.kosmaliczi.songover.common.audit.AuditLog;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaOwnerType;
import io.github.kosmaliczi.songover.media.spi.MediaOwnerPolicy;
import io.github.kosmaliczi.songover.media.spi.UploadEligibility;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
class TrackMediaOwnerPolicy implements MediaOwnerPolicy {

    private final TrackRepository trackRepository;
    private final ArtistAccess artistAccess;
    private final AuditLog auditLog;

    @Override
    public MediaOwnerType ownerType() {
        return MediaOwnerType.CATALOG_TRACK;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canManage(CurrentUser currentUser, UUID trackId) {
        return trackRepository.findById(trackId)
                .filter(track -> isManagedBy(currentUser, track))
                .isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public UploadEligibility check(CurrentUser currentUser, UUID trackId) {
        return trackRepository.findById(trackId)
                .map(track -> eligibilityFor(currentUser, track))
                .orElse(UploadEligibility.OWNER_NOT_FOUND);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public UploadEligibility reserveForProcessing(CurrentUser currentUser, UUID trackId) {
        return trackRepository.findWithLockById(trackId)
                .map(track -> startProcessingIfEligible(currentUser, track))
                .orElse(UploadEligibility.OWNER_NOT_FOUND);
    }

    private UploadEligibility eligibilityFor(CurrentUser currentUser, Track track) {
        if (isManagedBy(currentUser, track)) {
            return eligibilityOf(track);
        }
        return track.isPublished()
                ? UploadEligibility.ACCESS_DENIED
                : UploadEligibility.OWNER_NOT_FOUND;
    }

    private boolean isManagedBy(CurrentUser currentUser, Track track) {
        return artistAccess.canManage(currentUser, track.getArtist().getId());
    }

    private UploadEligibility startProcessingIfEligible(CurrentUser currentUser, Track track) {
        UploadEligibility eligibility = eligibilityFor(currentUser, track);
        if (eligibility == UploadEligibility.ELIGIBLE) {
            track.startProcessing();
            auditLog.record(currentUser, AuditAction.TRACK_AUDIO_UPLOADED, track.getArtist().getId(), track.getId());
            log.info("Track {} moved to PROCESSING", track.getId());
        }
        return eligibility;
    }

    private UploadEligibility eligibilityOf(Track track) {
        return track.canStartProcessing()
                ? UploadEligibility.ELIGIBLE
                : UploadEligibility.NOT_ACCEPTING_UPLOAD;
    }
}
