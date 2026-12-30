package io.github.kosmaliczi.songover.catalog.track.api;

import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackResponse;
import io.github.kosmaliczi.songover.catalog.track.application.TrackService;
import io.github.kosmaliczi.songover.catalog.track.domain.model.TrackStatus;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/studio")
@RequiredArgsConstructor
public class StudioTrackController {

    private final TrackService trackService;

    @GetMapping("/artists/{artistId}/tracks")
    public ResponseEntity<PagedModel<TrackResponse>> getArtistTracks(CurrentUser currentUser,
                                                                     @PathVariable UUID artistId,
                                                                     @RequestParam(required = false) TrackStatus status,
                                                                     @Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(
                trackService.getManagedTracks(currentUser, artistId, status, pageQuery)));
    }

    @GetMapping("/tracks/{trackId}")
    public ResponseEntity<TrackResponse> getTrackById(CurrentUser currentUser, @PathVariable UUID trackId) {
        return ResponseEntity.ok(trackService.getManagedTrackById(currentUser, trackId));
    }
}
