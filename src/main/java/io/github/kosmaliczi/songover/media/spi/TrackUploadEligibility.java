package io.github.kosmaliczi.songover.media.spi;

import java.util.UUID;

public interface TrackUploadEligibility {

    /**
     * Read-only pre-check. Lets an upload fail fast before the file is sent,
     * but does not reserve anything, so the answer can be outdated a moment later.
     */
    UploadEligibility check(UUID trackId);

    /**
     * Moves the track to processing if it still accepts an upload. Must run inside
     * the caller's transaction: the track row stays locked until that transaction ends,
     * so two uploads for the same track cannot both be accepted.
     */
    UploadEligibility reserveForProcessing(UUID trackId);
}
