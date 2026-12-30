package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class ProcessingAttempts {

    private final UploadRepository uploadRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<Upload> register(UUID uploadId) {
        return uploadRepository.findWithAssetById(uploadId)
                .map(upload -> {
                    upload.registerProcessingAttempt();
                    return upload;
                });
    }
}
