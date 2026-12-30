package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.asset.domain.model.Rendition;
import io.github.kosmaliczi.songover.media.asset.domain.model.RenditionKind;
import io.github.kosmaliczi.songover.media.asset.domain.repository.MediaAssetRepository;
import io.github.kosmaliczi.songover.media.asset.domain.repository.RenditionRepository;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.events.AudioProcessingFailed;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class ProcessingResults {

    private final MediaAssetRepository mediaAssetRepository;
    private final RenditionRepository renditionRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public boolean saveSuccess(Upload upload, ProcessedAudio processed) {
        Optional<MediaAsset> found = mediaAssetRepository.findById(upload.getAsset().getId());
        if (found.isEmpty()) {
            return false;
        }
        MediaAsset asset = found.get();

        saveRendition(asset, new StoredFile(RenditionKind.ORIGINAL,
                upload.getObjectKey(), upload.getContentType(), null, upload.getSizeBytes()));
        processed.files().forEach(file -> saveRendition(asset, file));
        processed.loudness().ifPresentOrElse(
                loudness -> asset.updateLoudness(loudness.integratedLufs(), loudness.truePeakDbtp()),
                () -> asset.updateLoudness(null, null));
        asset.markAsReady();

        eventPublisher.publishEvent(new AudioProcessed(upload.getId(), asset.getOwnerType(),
                asset.getOwnerId(), processed.metadata().durationMs()));
        return true;
    }

    @Transactional
    public void saveFailure(Upload upload, String reason) {
        mediaAssetRepository.findById(upload.getAsset().getId()).ifPresent(MediaAsset::markAsFailed);
        eventPublisher.publishEvent(new AudioProcessingFailed(upload.getId(), upload.getAsset().getOwnerType(),
                upload.getAsset().getOwnerId(), reason));
    }

    private void saveRendition(MediaAsset asset, StoredFile file) {
        Rendition rendition = renditionRepository.findByAssetIdAndKind(asset.getId(), file.kind())
                .orElseGet(() -> new Rendition(asset.getId(), file.kind()));
        rendition.replaceFile(file.objectKey(), file.contentType(), file.bitrateKbps(), file.sizeBytes());
        renditionRepository.save(rendition);
    }
}
