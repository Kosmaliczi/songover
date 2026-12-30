package io.github.kosmaliczi.songover.media.spi;

import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaOwnerType;

import java.util.UUID;

public interface MediaOwnerPolicy {

    MediaOwnerType ownerType();

    boolean canManage(CurrentUser currentUser, UUID ownerId);

    UploadEligibility check(CurrentUser currentUser, UUID ownerId);

    UploadEligibility reserveForProcessing(CurrentUser currentUser, UUID ownerId);
}
