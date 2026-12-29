package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.AudioProcessing;
import io.github.kosmaliczi.songover.media.events.UploadCompleted;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.infrastructure.storage.PresignedUpload;
import io.github.kosmaliczi.songover.media.spi.TrackUploadEligibility;
import io.github.kosmaliczi.songover.media.spi.UploadEligibility;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadRequest;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadResponse;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadUrlResponse;
import io.github.kosmaliczi.songover.media.upload.api.mapper.UploadMapper;
import io.github.kosmaliczi.songover.media.upload.domain.exception.FileNotUploadedException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.InvalidUploadSizeException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.TrackNotAcceptingUploadException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UnsupportedAudioFormatException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UploadNotFoundException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UploadTrackAccessDeniedException;
import io.github.kosmaliczi.songover.media.upload.domain.exception.UploadTrackNotFoundException;
import io.github.kosmaliczi.songover.media.upload.domain.model.AudioFormat;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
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
    private final AudioProcessing audioProcessing;
    private final UploadProperties uploadProperties;

    @Override
    @Transactional
    public UploadUrlResponse createUpload(CurrentUser currentUser, UUID trackId, UploadRequest request) {
        AudioFormat.fromContentType(request.contentType())
                .orElseThrow(() -> UnsupportedAudioFormatException.forContentType(request.contentType()));
        verifySize(request.sizeBytes());
        verifyTrackAcceptsUpload(currentUser, trackId);
        Upload upload = uploadRepository.save(new Upload(trackId, request.contentType(), request.sizeBytes()));
        PresignedUpload presigned = audioStorage.createUploadUrl(
                upload.getObjectKey(), upload.getContentType(), upload.getSizeBytes());
        return new UploadUrlResponse(upload.getId(), presigned.url(), presigned.expiresAt());
    }

    @Override
    @Transactional
    public UploadResponse completeUpload(CurrentUser currentUser, UUID uploadId) {
        Upload upload = findManagedUpload(currentUser, uploadId);
        boolean fileMatches = audioStorage.findObjectSize(upload.getObjectKey())
                .filter(size -> size == upload.getSizeBytes())
                .isPresent();
        if (!fileMatches) {
            throw new FileNotUploadedException(uploadId);
        }
        upload.markAsUploaded();
        reserveTrack(currentUser, upload.getTrackId());
        requestProcessing(upload);
        return uploadMapper.toResponse(upload);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public UploadResponse uploadFile(CurrentUser currentUser, UUID trackId, String filename,
                                     long sizeBytes, InputStream content) {
        AudioFormat format = AudioFormat.fromFilename(filename)
                .orElseThrow(() -> UnsupportedAudioFormatException.forFilename(filename));
        verifySize(sizeBytes);
        verifyTrackAcceptsUpload(currentUser, trackId);

        Upload upload = new Upload(trackId, format.contentType(), sizeBytes);
        audioStorage.putObject(upload.getObjectKey(), upload.getContentType(), sizeBytes, content);

        try {
            return transactionOperations.execute(status -> {
                reserveTrack(currentUser, trackId);
                upload.markAsUploaded();
                Upload saved = uploadRepository.save(upload);
                requestProcessing(saved);
                return uploadMapper.toResponse(saved);
            });
        } catch (RuntimeException ex) {
            deleteStoredFile(upload);
            throw ex;
        }
    }

    @Override
    public UploadResponse getUploadById(CurrentUser currentUser, UUID uploadId) {
        return uploadMapper.toResponse(findManagedUpload(currentUser, uploadId));
    }

    private Upload findManagedUpload(CurrentUser currentUser, UUID uploadId) {
        return uploadRepository.findById(uploadId)
                .filter(upload -> trackUploadEligibility.canManage(currentUser, upload.getTrackId()))
                .orElseThrow(() -> new UploadNotFoundException(uploadId));
    }

    private void verifySize(long sizeBytes) {
        if (sizeBytes <= 0) {
            throw new InvalidUploadSizeException("File is empty");
        }
        if (sizeBytes > uploadProperties.maxSize().toBytes()) {
            throw new InvalidUploadSizeException(uploadProperties.maxSizeExceededMessage());
        }
    }

    private void reserveTrack(CurrentUser currentUser, UUID trackId) {
        throwIfNotEligible(trackId, trackUploadEligibility.reserveForProcessing(currentUser, trackId));
    }

    private void requestProcessing(Upload upload) {
        audioProcessing.requestProcessing(upload.getId());
        eventPublisher.publishEvent(new UploadCompleted(upload.getId(), upload.getTrackId()));
    }

    private void deleteStoredFile(Upload upload) {
        try {
            audioStorage.deleteObject(upload.getObjectKey());
        } catch (RuntimeException ex) {
            log.warn("Could not delete file {} of rejected upload", upload.getObjectKey(), ex);
        }
    }

    private void verifyTrackAcceptsUpload(CurrentUser currentUser, UUID trackId) {
        throwIfNotEligible(trackId, trackUploadEligibility.check(currentUser, trackId));
    }

    private void throwIfNotEligible(UUID trackId, UploadEligibility eligibility) {
        switch (eligibility) {
            case TRACK_NOT_FOUND -> throw new UploadTrackNotFoundException(trackId);
            case TRACK_ACCESS_DENIED -> throw new UploadTrackAccessDeniedException(trackId);
            case TRACK_NOT_ACCEPTING_UPLOAD -> throw new TrackNotAcceptingUploadException(trackId);
            case ELIGIBLE -> {
            }
        }
    }
}
