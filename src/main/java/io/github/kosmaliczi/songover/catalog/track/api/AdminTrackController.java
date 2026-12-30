package io.github.kosmaliczi.songover.catalog.track.api;

import io.github.kosmaliczi.songover.catalog.track.api.dto.TrackResponse;
import io.github.kosmaliczi.songover.catalog.track.application.TrackService;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/tracks")
@RequiredArgsConstructor
public class AdminTrackController {

    private final TrackService trackService;

    @PostMapping("/{trackId}/block")
    public ResponseEntity<TrackResponse> blockTrack(CurrentUser currentUser, @PathVariable UUID trackId) {
        return ResponseEntity.ok(trackService.blockTrack(currentUser, trackId));
    }

    @PostMapping("/{trackId}/unblock")
    public ResponseEntity<TrackResponse> unblockTrack(CurrentUser currentUser, @PathVariable UUID trackId) {
        return ResponseEntity.ok(trackService.unblockTrack(currentUser, trackId));
    }
}
