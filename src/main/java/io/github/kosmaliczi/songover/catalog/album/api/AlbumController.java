package io.github.kosmaliczi.songover.catalog.album.api;

import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumPatchRequest;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumRequest;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumResponse;
import io.github.kosmaliczi.songover.catalog.album.application.AlbumService;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping
    public ResponseEntity<PagedModel<AlbumResponse>> getAlbums(@RequestParam(required = false) UUID artistId,
                                                               @Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(albumService.getAlbums(artistId, pageQuery)));
    }

    @GetMapping("/{albumId}")
    public ResponseEntity<AlbumResponse> getAlbumById(@PathVariable UUID albumId) {
        return ResponseEntity.ok(albumService.getAlbumById(albumId));
    }

    @PostMapping
    public ResponseEntity<AlbumResponse> addAlbum(CurrentUser currentUser, @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.addAlbum(currentUser, request));
    }

    @PatchMapping("/{albumId}")
    public ResponseEntity<AlbumResponse> patchAlbum(CurrentUser currentUser,
                                                    @PathVariable UUID albumId,
                                                    @Valid @RequestBody AlbumPatchRequest request) {
        return ResponseEntity.ok(albumService.patchAlbumById(currentUser, request, albumId));
    }

    @DeleteMapping("/{albumId}")
    public ResponseEntity<Void> deleteAlbum(CurrentUser currentUser, @PathVariable UUID albumId) {
        albumService.deleteAlbumById(currentUser, albumId);
        return ResponseEntity.noContent().build();
    }
}