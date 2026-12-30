package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaOwner;
import io.github.kosmaliczi.songover.media.asset.application.MediaAssetService;
import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.events.UploadCompleted;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.infrastructure.storage.PresignedUpload;
import io.github.kosmaliczi.songover.media.processing.application.AudioProcessing;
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
    private final MediaOwnerPolicies mediaOwnerPolicies;
    private final MediaAssetService mediaAssetService;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionOperations transactionOperations;
    private final AudioProcessing audioProcessing;
    private final UploadProperties uploadProperties;

    @Override
    @Transactional
    public UploadUrlResponse createUpload(CurrentUser currentUser, MediaOwner owner, UploadRequest request) {
        AudioFormat.fromContentType(request.contentType())
                .orElseThrow(() -> UnsupportedAudioFormatException.forContentType(request.contentType()));
        verifySize(request.sizeBytes());
        verifyOwnerAcceptsUpload(currentUser, owner);
        MediaAsset asset = mediaAssetService.findOrCreate(currentUser, owner);
        Upload upload = uploadRepository.save(
                new Upload(asset, asset.newOriginalKey(), request.contentType(), request.sizeBytes()));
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
        reserveOwner(currentUser, upload.getAsset().owner());
        requestProcessing(upload);
        return uploadMapper.toResponse(upload);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public UploadResponse uploadFile(CurrentUser currentUser, MediaOwner owner, String filename,
                                     long sizeBytes, InputStream content) {
        AudioFormat format = AudioFormat.fromFilename(filename)
                .orElseThrow(() -> UnsupportedAudioFormatException.forFilename(filename));
        verifySize(sizeBytes);
        verifyOwnerAcceptsUpload(currentUser, owner);

        String objectKey = mediaAssetService.findOrCreate(currentUser, owner).newOriginalKey();
        audioStorage.putObject(objectKey, format.contentType(), sizeBytes, content);

        try {
            return transactionOperations.execute(status -> {
                reserveOwner(currentUser, owner);
                MediaAsset asset = mediaAssetService.findOrCreate(currentUser, owner);
                Upload upload = new Upload(asset, objectKey, format.contentType(), sizeBytes);
                upload.markAsUploaded();
                Upload saved = uploadRepository.save(upload);
                requestProcessing(saved);
                return uploadMapper.toResponse(saved);
            });
        } catch (RuntimeException ex) {
            deleteStoredFile(objectKey);
            throw ex;
        }
    }

    @Override
    public UploadResponse getUploadById(CurrentUser currentUser, UUID uploadId) {
        return uploadMapper.toResponse(findManagedUpload(currentUser, uploadId));
    }

    private Upload findManagedUpload(CurrentUser currentUser, UUID uploadId) {
        return uploadRepository.findWithAssetById(uploadId)
                .filter(upload -> canManage(currentUser, upload.getAsset().owner()))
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

    private boolean canManage(CurrentUser currentUser, MediaOwner owner) {
        return mediaOwnerPolicies.forType(owner.type()).canManage(currentUser, owner.id());
    }

    private void reserveOwner(CurrentUser currentUser, MediaOwner owner) {
        throwIfNotEligible(owner,
                mediaOwnerPolicies.forType(owner.type()).reserveForProcessing(currentUser, owner.id()));
    }

    private void requestProcessing(Upload upload) {
        MediaAsset asset = upload.getAsset();
        asset.markAsProcessing();
        audioProcessing.requestProcessing(upload.getId());
        eventPublisher.publishEvent(new UploadCompleted(upload.getId(), asset.getOwnerType(), asset.getOwnerId()));
    }

    private void deleteStoredFile(String objectKey) {
        try {
            audioStorage.deleteObject(objectKey);
        } catch (RuntimeException ex) {
            log.warn("Could not delete file {} of rejected upload", objectKey, ex);
        }
    }

    private void verifyOwnerAcceptsUpload(CurrentUser currentUser, MediaOwner owner) {
        throwIfNotEligible(owner, mediaOwnerPolicies.forType(owner.type()).check(currentUser, owner.id()));
    }

    private void throwIfNotEligible(MediaOwner owner, UploadEligibility eligibility) {
        switch (eligibility) {
            case OWNER_NOT_FOUND -> throw new UploadTrackNotFoundException(owner.id());
            case ACCESS_DENIED -> throw new UploadTrackAccessDeniedException(owner.id());
            case NOT_ACCEPTING_UPLOAD -> throw new TrackNotAcceptingUploadException(owner.id());
            case ELIGIBLE -> {
            }
        }
    }
}
