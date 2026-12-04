package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.api.TrackMediaCleanup;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
class TrackMediaCleanupService implements TrackMediaCleanup {

    private final UploadRepository uploadRepository;
    private final AudioStorage audioStorage;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void discardTrackMedia(UUID trackId) {
        eventPublisher.publishEvent(new TrackMediaDiscardRequested(trackId));
    }

    /**
     * Files go first: if storage fails, the transaction rolls back, the upload rows stay
     * and the whole cleanup is retried later. Deleting by prefix also removes files that
     * never got an upload row, such as a presigned upload sent after the track was deleted.
     */
    @ApplicationModuleListener
    void on(TrackMediaDiscardRequested event) {
        int files = audioStorage.deleteAllWithPrefix(Upload.objectKeyPrefix(event.trackId()));
        uploadRepository.deleteAllByTrackId(event.trackId());
        log.info("Media of deleted track {} removed, {} file(s)", event.trackId(), files);
    }

    public record TrackMediaDiscardRequested(UUID trackId) {
    }
}
