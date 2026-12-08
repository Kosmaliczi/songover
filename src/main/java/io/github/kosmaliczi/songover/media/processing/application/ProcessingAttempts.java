package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Counts processing attempts in a transaction of its own. The listener that processes the
 * upload rolls back when it fails, and with it every change it made, so an attempt counted
 * there would be lost exactly when it matters.
 */
@Component
@RequiredArgsConstructor
class ProcessingAttempts {

    private final UploadRepository uploadRepository;

    /**
     * @return the upload with the attempt already counted, or empty when the upload no longer
     * exists (its track was deleted in the meantime)
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<Upload> register(UUID uploadId) {
        return uploadRepository.findById(uploadId)
                .map(upload -> {
                    upload.registerProcessingAttempt();
                    return upload;
                });
    }
}
