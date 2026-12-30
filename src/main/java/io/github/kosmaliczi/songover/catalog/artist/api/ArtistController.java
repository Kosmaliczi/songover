package io.github.kosmaliczi.songover.catalog.artist.api;

import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistPatchRequest;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistRequest;
import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistResponse;
import io.github.kosmaliczi.songover.catalog.artist.application.ArtistService;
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
@RequestMapping("/api/v1/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping
    public ResponseEntity<PagedModel<ArtistResponse>> getArtists(@Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(artistService.getArtists(pageQuery)));
    }

    @GetMapping("/{artistId}")
    public ResponseEntity<ArtistResponse> getArtistById(@PathVariable UUID artistId) {
        return ResponseEntity.ok(artistService.getArtistById(artistId));
    }

    @PostMapping
    public ResponseEntity<ArtistResponse> addArtist(CurrentUser currentUser,
                                                    @Valid @RequestBody ArtistRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistService.addArtist(currentUser, request));
    }

    @PatchMapping("/{artistId}")
    public ResponseEntity<ArtistResponse> patchArtist(CurrentUser currentUser,
                                                      @PathVariable UUID artistId,
                                                      @Valid @RequestBody ArtistPatchRequest request) {
        return ResponseEntity.ok(artistService.patchArtistById(currentUser, request, artistId));
    }

    @DeleteMapping("/{artistId}")
    public ResponseEntity<Void> deleteArtist(CurrentUser currentUser, @PathVariable UUID artistId) {
        artistService.deleteArtistById(currentUser, artistId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{artistId}/activate")
    public ResponseEntity<ArtistResponse> activateArtist(CurrentUser currentUser, @PathVariable UUID artistId) {
        return ResponseEntity.ok(artistService.activateArtist(currentUser, artistId));
    }
}
