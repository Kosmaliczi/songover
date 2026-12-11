package io.github.kosmaliczi.songover.media.processing.application;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

@Slf4j
@Component
class ProcessingSlots {

    private final Semaphore slots;

    ProcessingSlots(ProcessingProperties properties) {
        this.slots = new Semaphore(properties.concurrency(), true);
    }

    <T> T run(UUID uploadId, Supplier<T> work) {
        acquire(uploadId);
        try {
            return work.get();
        } finally {
            slots.release();
        }
    }

    private void acquire(UUID uploadId) {
        if (slots.tryAcquire()) {
            return;
        }
        log.debug("Upload {} is waiting for a free processing slot", uploadId);
        try {
            slots.acquire();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for a processing slot", ex);
        }
    }
}
