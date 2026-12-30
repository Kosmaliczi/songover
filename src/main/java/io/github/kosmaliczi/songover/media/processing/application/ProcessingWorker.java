package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.infrastructure.audio.InvalidAudioFileException;
import io.github.kosmaliczi.songover.media.processing.domain.model.ProcessingJob;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ConditionalOnProperty(name = "songover.processing.worker-enabled", matchIfMissing = true)
class ProcessingWorker {

    private static final int SHUTDOWN_TIMEOUT_SECONDS = 10;

    private final ProcessingQueue processingQueue;
    private final AudioPipeline audioPipeline;
    private final ProcessingResults processingResults;
    private final ProcessingProperties properties;
    private final Semaphore slots;
    private final Set<ProcessingJob> running = ConcurrentHashMap.newKeySet();
    private final ExecutorService executor =
            Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("processing-", 0).factory());
    private volatile boolean stopping;

    ProcessingWorker(ProcessingQueue processingQueue, AudioPipeline audioPipeline,
                     ProcessingResults processingResults, ProcessingProperties properties) {
        this.processingQueue = processingQueue;
        this.audioPipeline = audioPipeline;
        this.processingResults = processingResults;
        this.properties = properties;
        this.slots = new Semaphore(properties.concurrency());
    }

    @Scheduled(fixedDelayString = "${songover.processing.poll-interval}")
    void poll() {
        while (!stopping && slots.tryAcquire()) {
            boolean started = false;
            try {
                Optional<ProcessingJob> job = processingQueue.claimNext();
                if (job.isEmpty()) {
                    return;
                }
                executor.execute(() -> workFrom(job.get()));
                started = true;
            } finally {
                if (!started) {
                    slots.release();
                }
            }
        }
    }

    @Scheduled(fixedDelayString = "${songover.processing.lease-renewal-interval}")
    void renewLeases() {
        processingQueue.extendLeases(running);
    }

    @PreDestroy
    void stop() throws InterruptedException {
        stopping = true;
        executor.shutdownNow();
        if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            log.warn("Processing did not stop in time, unfinished steps will be picked up after their lease expires");
        }
    }

    private void workFrom(ProcessingJob first) {
        try {
            Optional<ProcessingJob> job = Optional.of(first);
            while (job.isPresent()) {
                process(job.get());
                job = stopping ? Optional.empty() : processingQueue.claimNext();
            }
        } catch (RuntimeException ex) {
            log.error("Processing queue is not available", ex);
        } finally {
            slots.release();
        }
    }

    private void process(ProcessingJob job) {
        running.add(job);
        try {
            if (job.getAttempts() > properties.maxAttempts()) {
                fail(job, "Processing was interrupted too many times");
                return;
            }
            audioPipeline.run(job);
        } catch (InvalidAudioFileException ex) {
            log.warn("Upload {} is not valid audio: {}", job.getUploadId(), ex.getMessage());
            fail(job, ex.getMessage());
        } catch (RuntimeException ex) {
            handleError(job, ex);
        } finally {
            running.remove(job);
        }
    }

    private void handleError(ProcessingJob job, RuntimeException ex) {
        if (stopping) {
            Thread.interrupted();
            log.info("Step {} of upload {} interrupted by shutdown", job.getStep(), job.getUploadId());
            processingQueue.release(job);
        } else if (job.getAttempts() < properties.maxAttempts()) {
            log.warn("Step {} of upload {} failed (attempt {} of {}), will be retried",
                    job.getStep(), job.getUploadId(), job.getAttempts(), properties.maxAttempts(), ex);
            processingQueue.retryLater(job);
        } else {
            log.error("Step {} of upload {} failed for the last time (attempt {} of {})",
                    job.getStep(), job.getUploadId(), job.getAttempts(), properties.maxAttempts(), ex);
            fail(job, "Step " + job.getStep() + " failed after " + job.getAttempts()
                    + " attempts: " + ex.getMessage());
        }
    }

    private void fail(ProcessingJob job, String reason) {
        processingResults.saveFailure(job, reason);
    }
}
