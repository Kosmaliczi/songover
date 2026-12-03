package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.media.spi.TrackUploadEligibility;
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
class TrackUploadEligibilityAdapter implements TrackUploadEligibility {

    private final TrackRepository trackRepository;

    @Override
    @Transactional(readOnly = true)
    public UploadEligibility check(UUID trackId) {
        return trackRepository.findById(trackId)
                .map(this::eligibilityOf)
                .orElse(UploadEligibility.TRACK_NOT_FOUND);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public UploadEligibility reserveForProcessing(UUID trackId) {
        return trackRepository.findWithLockById(trackId)
                .map(this::startProcessingIfEligible)
                .orElse(UploadEligibility.TRACK_NOT_FOUND);
    }

    private UploadEligibility startProcessingIfEligible(Track track) {
        UploadEligibility eligibility = eligibilityOf(track);
        if (eligibility == UploadEligibility.ELIGIBLE) {
            track.startProcessing();
            log.info("Track {} moved to PROCESSING", track.getId());
        }
        return eligibility;
    }

    private UploadEligibility eligibilityOf(Track track) {
        return track.canStartProcessing()
                ? UploadEligibility.ELIGIBLE
                : UploadEligibility.TRACK_NOT_ACCEPTING_UPLOAD;
    }
}
