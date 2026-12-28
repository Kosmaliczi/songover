package io.github.kosmaliczi.songover.catalog.artist.api;

import io.github.kosmaliczi.songover.catalog.artist.api.dto.ArtistResponse;
import io.github.kosmaliczi.songover.catalog.artist.application.ArtistService;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/studio/me/artists")
@RequiredArgsConstructor
public class StudioArtistController {

    private final ArtistService artistService;

    @GetMapping
    public ResponseEntity<PagedModel<ArtistResponse>> getMyArtists(CurrentUser currentUser,
                                                                   @Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(artistService.getManagedArtists(currentUser, pageQuery)));
    }
}
