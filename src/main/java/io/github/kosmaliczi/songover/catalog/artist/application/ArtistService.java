package io.github.kosmaliczi.songover.catalog.artist.application;

import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistPatchRequest;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistRequest;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistResponse;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface ArtistService {

    Page<ArtistResponse> getArtists(PageQuery pageQuery);

    Page<ArtistResponse> getManagedArtists(CurrentUser currentUser, PageQuery pageQuery);

    ArtistResponse getArtistById(UUID artistId);

    ArtistResponse addArtist(CurrentUser currentUser, ArtistRequest request);

    ArtistResponse patchArtistById(CurrentUser currentUser, ArtistPatchRequest request, UUID artistId);

    void deleteArtistById(CurrentUser currentUser, UUID artistId);

    ArtistResponse activateArtist(CurrentUser currentUser, UUID artistId);
}
