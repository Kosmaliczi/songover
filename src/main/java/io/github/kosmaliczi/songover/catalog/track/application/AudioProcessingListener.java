package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.catalog.track.domain.repository.TrackRepository;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.events.AudioProcessingFailed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * A result for a track that no longer exists is skipped instead of failing. A failing listener
 * leaves its event unfinished, and Spring Modulith would retry it after every restart forever,
 * although there is nothing left to update.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class AudioProcessingListener {

    private final TrackRepository trackRepository;

    @ApplicationModuleListener
    void on(AudioProcessed event) {
        trackRepository.findById(event.trackId()).ifPresentOrElse(
                track -> {
                    track.markAsReady(event.durationSeconds());
                    log.info("Track {} is READY, duration {} s", track.getId(), event.durationSeconds());
                },
                () -> log.warn("Track {} no longer exists, processing result skipped", event.trackId()));
    }

    @ApplicationModuleListener
    void on(AudioProcessingFailed event) {
        trackRepository.findById(event.trackId()).ifPresentOrElse(
                track -> {
                    track.markAsFailed();
                    log.warn("Track {} FAILED processing: {}", track.getId(), event.reason());
                },
                () -> log.warn("Track {} no longer exists, processing failure skipped", event.trackId()));
    }
}
