package io.github.kosmaliczi.songover.artistry.access;

import java.util.UUID;

public interface ArtistMembership {

    void addOwner(UUID artistId, UUID accountId);

    void removeArtist(UUID artistId);
}
