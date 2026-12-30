package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.processing.domain.model.ProcessingJob;
import io.github.kosmaliczi.songover.media.processing.domain.repository.ProcessingJobRepository;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
class ProcessingQueue implements AudioProcessing {

    private final ProcessingJobRepository processingJobRepository;
    private final ProcessingProperties properties;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void requestProcessing(Upload upload) {
        processingJobRepository.deleteAllByAssetId(upload.getAsset().getId());
        processingJobRepository.save(new ProcessingJob(upload.getId()));
    }

    @Transactional
    public Optional<ProcessingJob> claimNext() {
        return processingJobRepository.findNextAvailable(Instant.now())
                .map(job -> {
                    job.claim(properties.lease());
                    return processingJobRepository.saveAndFlush(job);
                });
    }

    @Transactional
    public void extendLeases(Collection<ProcessingJob> jobs) {
        Instant availableAt = Instant.now().plus(properties.lease());
        jobs.forEach(job -> processingJobRepository.extendLease(job.getUploadId(), job.getVersion(), availableAt));
    }

    @Transactional
    public void retryLater(ProcessingJob claimed) {
        update(claimed, job -> job.retryAfter(properties.retryDelay()));
    }

    @Transactional
    public void release(ProcessingJob claimed) {
        update(claimed, ProcessingJob::release);
    }

    private void update(ProcessingJob claimed, Consumer<ProcessingJob> change) {
        processingJobRepository.findWithLockByUploadId(claimed.getUploadId())
                .filter(claimed::isSameClaimAs)
                .ifPresent(change);
    }
}
