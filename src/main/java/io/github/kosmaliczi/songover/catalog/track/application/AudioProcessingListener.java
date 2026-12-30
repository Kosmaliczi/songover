package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.catalog.track.domain.model.Track;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.media.api.MediaOwnerType;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.events.AudioProcessingFailed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
class AudioProcessingListener {

    private final TrackRepository trackRepository;

    @ApplicationModuleListener
    void on(AudioProcessed event) {
        if (event.ownerType() != MediaOwnerType.CATALOG_TRACK) {
            return;
        }
        findTrackAbleToBecome(event.ownerId(), TrackStatus.READY).ifPresent(track -> {
            track.markAsReady(event.durationMs());
            log.info("Track {} is READY, duration {} ms", track.getId(), event.durationMs());
        });
    }

    @ApplicationModuleListener
    void on(AudioProcessingFailed event) {
        if (event.ownerType() != MediaOwnerType.CATALOG_TRACK) {
            return;
        }
        findTrackAbleToBecome(event.ownerId(), TrackStatus.FAILED).ifPresent(track -> {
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
