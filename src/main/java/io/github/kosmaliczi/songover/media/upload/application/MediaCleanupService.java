package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.api.MediaCleanup;
import io.github.kosmaliczi.songover.media.api.MediaOwner;
import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.asset.domain.repository.MediaAssetRepository;
import io.github.kosmaliczi.songover.media.asset.domain.repository.RenditionRepository;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
class MediaCleanupService implements MediaCleanup {

    private final MediaAssetRepository mediaAssetRepository;
    private final RenditionRepository renditionRepository;
    private final UploadRepository uploadRepository;
    private final AudioStorage audioStorage;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void discardMedia(MediaOwner owner) {
        eventPublisher.publishEvent(new MediaDiscardRequested(owner.type(), owner.id()));
    }

    @ApplicationModuleListener
    void on(MediaDiscardRequested event) {
        mediaAssetRepository.findByOwnerTypeAndOwnerId(event.ownerType(), event.ownerId())
                .ifPresent(this::discard);
    }

    private void discard(MediaAsset asset) {
        int files = audioStorage.deleteAllWithPrefix(asset.getStoragePrefix());
        renditionRepository.deleteAllByAssetId(asset.getId());
        uploadRepository.deleteAllByAssetId(asset.getId());
        mediaAssetRepository.delete(asset);
        log.info("Media of deleted {} {} removed, {} file(s)", asset.getOwnerType(), asset.getOwnerId(), files);
    }
}
