package io.github.kosmaliczi.songover.artistry.access;

import io.github.kosmaliczi.songover.common.security.CurrentUser;

import java.util.Set;
import java.util.UUID;

public interface ArtistAccess {

    boolean canManage(CurrentUser currentUser, UUID artistId);

    boolean isOwner(CurrentUser currentUser, UUID artistId);

    Set<UUID> managedArtistIds(CurrentUser currentUser);

    default void ensureCanManage(CurrentUser currentUser, UUID artistId) {
        if (!canManage(currentUser, artistId)) {
            throw new ArtistAccessDeniedException(artistId);
        }
    }

    default void ensureOwner(CurrentUser currentUser, UUID artistId) {
        ensureCanManage(currentUser, artistId);
        if (!isOwner(currentUser, artistId)) {
            throw new ArtistOwnerRequiredException(artistId);
        }
    }
}
