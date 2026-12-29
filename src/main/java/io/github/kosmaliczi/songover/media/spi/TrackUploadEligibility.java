package io.github.kosmaliczi.songover.media.spi;

import io.github.kosmaliczi.songover.common.security.CurrentUser;

import java.util.UUID;

public interface TrackUploadEligibility {

    boolean canManage(CurrentUser currentUser, UUID trackId);

    UploadEligibility check(CurrentUser currentUser, UUID trackId);

    UploadEligibility reserveForProcessing(CurrentUser currentUser, UUID trackId);
}
