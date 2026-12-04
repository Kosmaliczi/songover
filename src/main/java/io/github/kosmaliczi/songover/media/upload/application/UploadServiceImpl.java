package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.events.UploadCompleted;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.infrastructure.storage.PresignedUpload;
import io.github.kosmaliczi.songover.media.spi.TrackUploadEligibility;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadRequest;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadResponse;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadUrlResponse;
import io.github.kosmaliczi.songover.media.upload.api.mapper.UploadMapper;
import io.github.kosmaliczi.songover.media.upload.domain.exception.FileNotUploadedException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.InvalidUploadSizeException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.TrackNotAcceptingUploadException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UnsupportedAudioFormatException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UploadNotFoundException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UploadTrackNotFoundException;
import io.github.kosmaliczi.songover.media.upload.domain.model.AudioFormat;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class UploadServiceImpl implements UploadService {

    private final UploadRepository uploadRepository;
    private final AudioStorage audioStorage;
    private final UploadMapper uploadMapper;
    private final TrackUploadEligibility trackUploadEligibility;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionOperations transactionOperations;

    @Override
    @Transactional
    public UploadUrlResponse createUpload(UUID trackId, UploadRequest request) {
        verifyTrackAcceptsUpload(trackId);
        Upload upload = uploadRepository.save(new Upload(trackId, request.contentType(), request.sizeBytes()));
        PresignedUpload presigned = audioStorage.createUploadUrl(
                upload.getObjectKey(), upload.getContentType(), upload.getSizeBytes());
        return new UploadUrlResponse(upload.getId(), presigned.url(), presigned.expiresAt());
    }

    @Override
    @Transactional
    public UploadResponse completeUpload(UUID uploadId) {
        Upload upload = findUpload(uploadId);
        boolean fileMatches = audioStorage.findObjectSize(upload.getObjectKey())
                .filter(size -> size == upload.getSizeBytes())
                .isPresent();
        if (!fileMatches) {
            throw new FileNotUploadedException(uploadId);
        }
        upload.markAsUploaded();
        eventPublisher.publishEvent(new UploadCompleted(upload.getId(), upload.getTrackId()));
        return uploadMapper.toResponse(upload);
    }

    /**
     * Sends the file to storage outside any database transaction, so a large upload
     * does not hold a connection. The upload record is saved only after the file is stored.
     */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public UploadResponse uploadFile(UUID trackId, String filename, long sizeBytes, InputStream content) {
        AudioFormat format = AudioFormat.fromFilename(filename)
                .orElseThrow(() -> new UnsupportedAudioFormatException(filename));
        verifySize(sizeBytes);
        verifyTrackAcceptsUpload(trackId);

        Upload upload = new Upload(trackId, format.contentType(), sizeBytes);
        audioStorage.putObject(upload.getObjectKey(), upload.getContentType(), sizeBytes, content);

        return transactionOperations.execute(status -> {
            upload.markAsUploaded();
            Upload saved = uploadRepository.save(upload);
            eventPublisher.publishEvent(new UploadCompleted(saved.getId(), saved.getTrackId()));
            return uploadMapper.toResponse(saved);
        });
    }

    @Override
    public UploadResponse getUploadById(UUID uploadId) {
        return uploadMapper.toResponse(findUpload(uploadId));
    }

    private Upload findUpload(UUID uploadId) {
        return uploadRepository.findById(uploadId)
                .orElseThrow(() -> new UploadNotFoundException(uploadId));
    }

    private void verifySize(long sizeBytes) {
        if (sizeBytes <= 0) {
            throw new InvalidUploadSizeException("File is empty");
        }
        if (sizeBytes > Upload.MAX_SIZE_BYTES) {
            throw new InvalidUploadSizeException("File size must not exceed 200 MB");
        }
    }

    private void verifyTrackAcceptsUpload(UUID trackId) {
        switch (trackUploadEligibility.check(trackId)) {
            case TRACK_NOT_FOUND -> throw new UploadTrackNotFoundException(trackId);
            case TRACK_NOT_ACCEPTING_UPLOAD -> throw new TrackNotAcceptingUploadException(trackId);
            case ELIGIBLE -> {
            }
        }
    }
}
