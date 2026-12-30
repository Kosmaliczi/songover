package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.asset.domain.repository.MediaAssetRepository;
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
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
class AudioProcessingService implements AudioProcessing {

    private final ProcessingAttempts processingAttempts;
    private final MediaAssetRepository mediaAssetRepository;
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
            log.info("Upload {} is valid audio: {} / {}, {} ms",
                    upload.getId(), metadata.formatName(), metadata.codecName(), metadata.durationMs());
            updateAsset(upload, MediaAsset::markAsReady);
            eventPublisher.publishEvent(new AudioProcessed(upload.getId(), upload.getAsset().getOwnerType(),
                    upload.getAsset().getOwnerId(), metadata.durationMs()));
        } catch (InvalidAudioFileException ex) {
            log.warn("Upload {} is not valid audio: {}", upload.getId(), ex.getMessage());
            fail(upload, ex.getMessage());
        } catch (RuntimeException ex) {
            if (attempt < properties.maxAttempts()) {
                log.warn("Processing of upload {} failed (attempt {} of {}), will be retried",
                        upload.getId(), attempt, properties.maxAttempts(), ex);
                throw ex;
            }
            log.error("Processing of upload {} failed for the last time (attempt {} of {})",
                    upload.getId(), attempt, properties.maxAttempts(), ex);
            fail(upload, "Processing failed after " + attempt + " attempts: " + ex.getMessage());
        }
    }

    private void fail(Upload upload, String reason) {
        updateAsset(upload, MediaAsset::markAsFailed);
        eventPublisher.publishEvent(new AudioProcessingFailed(upload.getId(), upload.getAsset().getOwnerType(),
                upload.getAsset().getOwnerId(), reason));
    }

    private void updateAsset(Upload upload, Consumer<MediaAsset> change) {
        mediaAssetRepository.findById(upload.getAsset().getId()).ifPresent(change);
    }
}
