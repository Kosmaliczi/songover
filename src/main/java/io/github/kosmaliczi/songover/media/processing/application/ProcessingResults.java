package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.asset.domain.model.Rendition;
import io.github.kosmaliczi.songover.media.asset.domain.model.RenditionKind;
import io.github.kosmaliczi.songover.media.asset.domain.repository.RenditionRepository;
import io.github.kosmaliczi.songover.media.events.AudioProcessed;
import io.github.kosmaliczi.songover.media.events.AudioProcessingFailed;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioMetadata;
import io.github.kosmaliczi.songover.media.infrastructure.audio.Loudness;
import io.github.kosmaliczi.songover.media.processing.domain.model.ProcessingJob;
import io.github.kosmaliczi.songover.media.processing.domain.repository.ProcessingJobRepository;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.function.BiConsumer;

@Component
@RequiredArgsConstructor
class ProcessingResults {

    private final ProcessingJobRepository processingJobRepository;
    private final UploadRepository uploadRepository;
    private final RenditionRepository renditionRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public boolean saveValidated(ProcessingJob claimed, AudioMetadata metadata) {
        return apply(claimed, (job, upload) -> job.validated(metadata.durationMs()));
    }

    @Transactional
    public boolean saveTranscoded(ProcessingJob claimed, StoredFile stream, Optional<Loudness> loudness) {
        return apply(claimed, (job, upload) -> {
            MediaAsset asset = upload.getAsset();
            saveRendition(asset, new StoredFile(RenditionKind.ORIGINAL,
                    upload.getObjectKey(), upload.getContentType(), null, upload.getSizeBytes()));
            saveRendition(asset, stream);
            asset.updateLoudness(
                    loudness.map(Loudness::integratedLufs).orElse(null),
                    loudness.map(Loudness::truePeakDbtp).orElse(null));
            job.transcoded();
        });
    }

    @Transactional
    public boolean saveWaveform(ProcessingJob claimed, StoredFile waveform) {
        return apply(claimed, (job, upload) -> {
            MediaAsset asset = upload.getAsset();
            saveRendition(asset, waveform);
            asset.markAsReady();
            eventPublisher.publishEvent(new AudioProcessed(
                    upload.getId(), asset.getOwnerType(), asset.getOwnerId(), job.getDurationMs()));
            processingJobRepository.delete(job);
        });
    }

    @Transactional
    public boolean saveFailure(ProcessingJob claimed, String reason) {
        return apply(claimed, (job, upload) -> {
            MediaAsset asset = upload.getAsset();
            asset.markAsFailed();
            eventPublisher.publishEvent(new AudioProcessingFailed(
                    upload.getId(), asset.getOwnerType(), asset.getOwnerId(), reason));
            processingJobRepository.delete(job);
        });
    }

    private boolean apply(ProcessingJob claimed, BiConsumer<ProcessingJob, Upload> change) {
        Optional<ProcessingJob> current = processingJobRepository.findWithLockByUploadId(claimed.getUploadId())
                .filter(claimed::isSameClaimAs);
        Optional<Upload> upload = uploadRepository.findWithAssetById(claimed.getUploadId());
        if (current.isEmpty() || upload.isEmpty()) {
            return false;
        }
        change.accept(current.get(), upload.get());
        return true;
    }

    private void saveRendition(MediaAsset asset, StoredFile file) {
        Rendition rendition = renditionRepository.findByAssetIdAndKind(asset.getId(), file.kind())
                .orElseGet(() -> new Rendition(asset.getId(), file.kind()));
        rendition.replaceFile(file.objectKey(), file.contentType(), file.bitrateKbps(), file.sizeBytes());
        renditionRepository.save(rendition);
    }
}
