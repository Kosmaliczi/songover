package io.github.kosmaliczi.songover.catalog.track.application;

import io.github.kosmaliczi.songover.catalog.track.api.dto.PublicTrackResponse;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackAlbumRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackPatchRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackResponse;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface TrackService {

    Page<PublicTrackResponse> getPublishedTracks(UUID artistId, UUID albumId, PageQuery pageQuery);

    PublicTrackResponse getPublishedTrackById(UUID trackId);

    Page<TrackResponse> getManagedTracks(CurrentUser currentUser, UUID artistId, TrackStatus status,
                                         PageQuery pageQuery);

    TrackResponse getManagedTrackById(CurrentUser currentUser, UUID trackId);

    TrackResponse addTrack(CurrentUser currentUser, TrackRequest request);

    TrackResponse patchTrackById(CurrentUser currentUser, TrackPatchRequest request, UUID trackId);

    void deleteTrackById(CurrentUser currentUser, UUID trackId);

    TrackResponse publishTrack(CurrentUser currentUser, UUID trackId);

    TrackResponse unpublishTrack(CurrentUser currentUser, UUID trackId);

    TrackResponse blockTrack(CurrentUser currentUser, UUID trackId);

    TrackResponse unblockTrack(CurrentUser currentUser, UUID trackId);

    TrackResponse assignTrackToAlbum(CurrentUser currentUser, UUID trackId, TrackAlbumRequest request);

    void removeTrackFromAlbum(CurrentUser currentUser, UUID trackId);
}