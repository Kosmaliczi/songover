package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Last line of defence against a track stuck in processing: whatever went wrong on the way
 * (a lost event, a listener that kept failing), after the timeout the track becomes FAILED,
 * so it can be uploaded again or deleted.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(StuckProcessingProperties.class)
class StuckProcessingWatchdog {

    private final TrackRepository trackRepository;
    private final StuckProcessingProperties properties;

    @Scheduled(
            fixedDelayString = "${songover.catalog.stuck-processing.check-interval}",
            initialDelayString = "${songover.catalog.stuck-processing.check-interval}")
    @Transactional
    void failStuckTracks() {
        Instant startedBefore = Instant.now().minus(properties.timeout());
        List<Track> stuck = trackRepository.findAllByStatusAndProcessingStartedAtBefore(
                TrackStatus.PROCESSING, startedBefore);

        for (Track track : stuck) {
            track.markAsFailed();
            log.warn("Track {} was processing since {}, longer than {}, marked as FAILED",
                    track.getId(), track.getProcessingStartedAt(), properties.timeout());
        }
    }
}
