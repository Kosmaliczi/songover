package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.events.AudioProcessingFailed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Idempotent: a result that can no longer be applied is logged and skipped instead of failing.
 * That covers a track that no longer exists, a track that was blocked meanwhile, a repeated
 * event for a track that is already READY, and a result that arrived after the stuck processing
 * watchdog had already marked the track as FAILED. A failing listener leaves its event
 * unfinished, and Spring Modulith would retry it forever, although retrying cannot change
 * the outcome.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class AudioProcessingListener {

    private final TrackRepository trackRepository;

    @ApplicationModuleListener
    void on(AudioProcessed event) {
        findTrackAbleToBecome(event.trackId(), TrackStatus.READY).ifPresent(track -> {
            int durationMs = event.durationSeconds() * 1000;
            track.markAsReady(durationMs);
            log.info("Track {} is READY, duration {} ms", track.getId(), durationMs);
        });
    }

    @ApplicationModuleListener
    void on(AudioProcessingFailed event) {
        findTrackAbleToBecome(event.trackId(), TrackStatus.FAILED).ifPresent(track -> {
            track.markAsFailed();
            log.warn("Track {} FAILED processing: {}", track.getId(), event.reason());
        });
    }

    private Optional<Track> findTrackAbleToBecome(UUID trackId, TrackStatus target) {
        Optional<Track> track = trackRepository.findById(trackId);
        if (track.isEmpty()) {
            log.warn("Track {} no longer exists, processing result ({}) skipped", trackId, target);
            return Optional.empty();
        }
        TrackStatus current = track.get().getStatus();
        if (!current.canTransitionTo(target)) {
            log.warn("Track {} is {}, cannot become {}, processing result skipped",
                    trackId, current, target);
            return Optional.empty();
        }
        return track;
    }
}
