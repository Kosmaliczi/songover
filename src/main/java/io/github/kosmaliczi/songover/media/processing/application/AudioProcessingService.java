package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.api.AudioProcessing;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.events.AudioProcessingFailed;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioMetadata;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioProber;
import io.github.kosmaliczi.songover.media.infrastructure.audio.InvalidAudioFileException;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Processing fails in one of two ways, and they are handled differently:
 * <ul>
 *     <li>the file is not valid audio: trying again gives the same answer, so the failure is
 *     reported at once;</li>
 *     <li>anything else (storage down, ffprobe missing or too slow) may pass: the exception is
 *     rethrown, the event publication stays unfinished and is resubmitted later. Once the
 *     attempts run out, the failure is reported, so the track does not stay in processing.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
class AudioProcessingService implements AudioProcessing {

    private final ProcessingAttempts processingAttempts;
    private final ProcessingSlots processingSlots;
    private final AudioStorage audioStorage;
    private final AudioProber audioProber;
    private final ApplicationEventPublisher eventPublisher;
    private final ProcessingProperties properties;

    @Override
    @Transactional
    public void requestProcessing(UUID uploadId) {
        eventPublisher.publishEvent(new ProcessingRequested(uploadId));
    }

    @ApplicationModuleListener
    void on(ProcessingRequested event) {
        Optional<Upload> registered = processingAttempts.register(event.uploadId());
        if (registered.isEmpty()) {
            log.warn("Upload {} no longer exists, processing skipped", event.uploadId());
            return;
        }
        Upload upload = registered.get();
        int attempt = upload.getProcessingAttempts();

        try {
            AudioMetadata metadata = processingSlots.run(upload.getId(),
                    () -> audioStorage.withLocalCopy(upload.getObjectKey(), audioProber::probe));
            log.info("Upload {} is valid audio: {} / {}, {} s",
                    upload.getId(), metadata.formatName(), metadata.codecName(), metadata.durationSeconds());
            eventPublisher.publishEvent(
                    new AudioProcessed(upload.getId(), upload.getTrackId(), metadata.durationSeconds()));
        } catch (InvalidAudioFileException ex) {
            log.warn("Upload {} is not valid audio: {}", upload.getId(), ex.getMessage());
            eventPublisher.publishEvent(
                    new AudioProcessingFailed(upload.getId(), upload.getTrackId(), ex.getMessage()));
        } catch (RuntimeException ex) {
            if (attempt < properties.maxAttempts()) {
                log.warn("Processing of upload {} failed (attempt {} of {}), will be retried",
                        upload.getId(), attempt, properties.maxAttempts(), ex);
                throw ex;
            }
            log.error("Processing of upload {} failed for the last time (attempt {} of {})",
                    upload.getId(), attempt, properties.maxAttempts(), ex);
            eventPublisher.publishEvent(new AudioProcessingFailed(upload.getId(), upload.getTrackId(),
                    "Processing failed after " + attempt + " attempts: " + ex.getMessage()));
        }
    }
}
