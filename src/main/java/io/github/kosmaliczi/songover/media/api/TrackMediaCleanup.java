package io.github.kosmaliczi.songover.media.api;

import java.util.UUID;

public interface TrackMediaCleanup {

    /**
     * Schedules removal of all uploads and stored files of a deleted track. Call it inside the
     * transaction that deletes the track: the cleanup runs only after that transaction commits,
     * and is retried after a restart if it fails.
     */
    void discardTrackMedia(UUID trackId);
}
