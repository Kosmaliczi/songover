package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class ReplacedMediaCleanup {

    private final UploadRepository uploadRepository;
    private final AudioStorage audioStorage;

    @ApplicationModuleListener
    void on(AudioProcessed event) {
        uploadRepository.findWithAssetById(event.uploadId()).ifPresent(this::removeOlderThan);
    }

    private void removeOlderThan(Upload current) {
        MediaAsset asset = current.getAsset();
        List<Upload> replaced = uploadRepository.findAllByAssetIdAndUploadedAtBefore(
                asset.getId(), current.getUploadedAt());
        if (replaced.isEmpty()) {
            return;
        }
        replaced.forEach(upload -> removeFiles(asset, upload));
        uploadRepository.deleteAll(replaced);
        log.info("{} replaced upload(s) of {} {} removed", replaced.size(), asset.getOwnerType(), asset.getOwnerId());
    }

    private void removeFiles(MediaAsset asset, Upload upload) {
        audioStorage.deleteObject(upload.getObjectKey());
        audioStorage.deleteObject(asset.streamKey(upload.getId()));
        audioStorage.deleteObject(asset.waveformKey(upload.getId()));
    }
}
