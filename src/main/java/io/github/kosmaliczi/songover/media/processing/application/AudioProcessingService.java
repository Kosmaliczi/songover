package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.infrastructure.audio.InvalidAudioFileException;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
class AudioProcessingService implements AudioProcessing {

    private final ProcessingAttempts processingAttempts;
    private final AudioPipeline audioPipeline;
    private final ProcessingResults processingResults;
    private final AudioStorage audioStorage;
    private final ApplicationEventPublisher eventPublisher;
    private final ProcessingProperties properties;

    @Override
    @Transactional
    public void requestProcessing(UUID uploadId) {
        eventPublisher.publishEvent(new ProcessingRequested(uploadId));
    }

    @ApplicationModuleListener(propagation = Propagation.NOT_SUPPORTED)
    void on(ProcessingRequested event) {
        Optional<Upload> registered = processingAttempts.register(event.uploadId());
        if (registered.isEmpty()) {
            log.warn("Upload {} no longer exists, processing skipped", event.uploadId());
            return;
        }
        Upload upload = registered.get();
        int attempt = upload.getProcessingAttempts();

        try {
            process(upload);
        } catch (InvalidAudioFileException ex) {
            log.warn("Upload {} is not valid audio: {}", upload.getId(), ex.getMessage());
            processingResults.saveFailure(upload, ex.getMessage());
        } catch (RuntimeException ex) {
            if (attempt < properties.maxAttempts()) {
                log.warn("Processing of upload {} failed (attempt {} of {}), will be retried",
                        upload.getId(), attempt, properties.maxAttempts(), ex);
                throw ex;
            }
            log.error("Processing of upload {} failed for the last time (attempt {} of {})",
                    upload.getId(), attempt, properties.maxAttempts(), ex);
            processingResults.saveFailure(upload,
                    "Processing failed after " + attempt + " attempts: " + ex.getMessage());
        }
    }

    private void process(Upload upload) {
        ProcessedAudio processed = audioPipeline.process(upload);
        if (!processingResults.saveSuccess(upload, processed)) {
            log.warn("Media of upload {} was removed during processing, result discarded", upload.getId());
            processed.files().forEach(file -> audioStorage.deleteObject(file.objectKey()));
            return;
        }
        log.info("Upload {} processed: {} / {}, {} ms",
                upload.getId(), processed.metadata().formatName(), processed.metadata().codecName(),
                processed.metadata().durationMs());
    }
}
