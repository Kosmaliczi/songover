package io.github.kosmaliczi.songover.catalog.track.api;

import io.github.kosmaliczi.songover.catalog.track.api.dto.PublicTrackResponse;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackAlbumRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackPatchRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackRequest;
import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackResponse;
import io.github.kosmaliczi.songover.catalog.track.application.TrackService;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tracks")
@RequiredArgsConstructor
public class TrackController {

    private final TrackService trackService;

    @GetMapping
    public ResponseEntity<PagedModel<PublicTrackResponse>> getTracks(@RequestParam(required = false) UUID artistId,
                                                                     @RequestParam(required = false) UUID albumId,
                                                                     @Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(trackService.getPublishedTracks(artistId, albumId, pageQuery)));
    }

    @GetMapping("/{trackId}")
    public ResponseEntity<PublicTrackResponse> getTrackById(@PathVariable UUID trackId) {
        return ResponseEntity.ok(trackService.getPublishedTrackById(trackId));
    }

    @PostMapping
    public ResponseEntity<TrackResponse> addTrack(CurrentUser currentUser, @Valid @RequestBody TrackRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trackService.addTrack(currentUser, request));
    }

    @PatchMapping("/{trackId}")
    public ResponseEntity<TrackResponse> patchTrack(CurrentUser currentUser,
                                                    @PathVariable UUID trackId,
                                                    @Valid @RequestBody TrackPatchRequest request) {
        return ResponseEntity.ok(trackService.patchTrackById(currentUser, request, trackId));
    }

    @DeleteMapping("/{trackId}")
    public ResponseEntity<Void> deleteTrack(CurrentUser currentUser, @PathVariable UUID trackId) {
        trackService.deleteTrackById(currentUser, trackId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{trackId}/publish")
    public ResponseEntity<TrackResponse> publishTrack(CurrentUser currentUser, @PathVariable UUID trackId) {
        return ResponseEntity.ok(trackService.publishTrack(currentUser, trackId));
    }

    @PostMapping("/{trackId}/unpublish")
    public ResponseEntity<TrackResponse> unpublishTrack(CurrentUser currentUser, @PathVariable UUID trackId) {
        return ResponseEntity.ok(trackService.unpublishTrack(currentUser, trackId));
    }

    @PutMapping("/{trackId}/album")
    public ResponseEntity<TrackResponse> assignTrackToAlbum(CurrentUser currentUser,
                                                            @PathVariable UUID trackId,
                                                            @Valid @RequestBody TrackAlbumRequest request) {
        return ResponseEntity.ok(trackService.assignTrackToAlbum(currentUser, trackId, request));
    }

    @DeleteMapping("/{trackId}/album")
    public ResponseEntity<Void> removeTrackFromAlbum(CurrentUser currentUser, @PathVariable UUID trackId) {
        trackService.removeTrackFromAlbum(currentUser, trackId);
        return ResponseEntity.noContent().build();
    }
}