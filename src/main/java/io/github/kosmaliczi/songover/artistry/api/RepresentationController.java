package io.github.kosmaliczi.songover.artistry.api;

import io.github.kosmaliczi.songover.artistry.api.dto.RepresentationRequest;
import io.github.kosmaliczi.songover.artistry.api.dto.RepresentationResponse;
import io.github.kosmaliczi.songover.artistry.application.RepresentationService;
import io.github.kosmaliczi.songover.artistry.domain.model.RepresentationStatus;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RepresentationController {

    private final RepresentationService representationService;

    @GetMapping("/me/representations")
    public ResponseEntity<PagedModel<RepresentationResponse>> getMyRepresentations(
            CurrentUser currentUser,
            @RequestParam(required = false) RepresentationStatus status,
            @Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(
                representationService.getOwnRepresentations(currentUser, status, pageQuery)));
    }

    @GetMapping("/studio/artists/{artistId}/representations")
    public ResponseEntity<PagedModel<RepresentationResponse>> getArtistRepresentations(
            CurrentUser currentUser,
            @PathVariable UUID artistId,
            @RequestParam(required = false) RepresentationStatus status,
            @Valid @ParameterObject PageQuery pageQuery) {
        return ResponseEntity.ok(new PagedModel<>(
                representationService.getArtistRepresentations(currentUser, artistId, status, pageQuery)));
    }

    @PostMapping("/representations")
    public ResponseEntity<RepresentationResponse> invite(CurrentUser currentUser,
                                                         @Valid @RequestBody RepresentationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(representationService.invite(currentUser, request));
    }

    @PostMapping("/representations/{representationId}/accept")
    public ResponseEntity<RepresentationResponse> accept(CurrentUser currentUser,
                                                         @PathVariable UUID representationId) {
        return ResponseEntity.ok(representationService.accept(currentUser, representationId));
    }

    @PostMapping("/representations/{representationId}/reject")
    public ResponseEntity<RepresentationResponse> reject(CurrentUser currentUser,
                                                         @PathVariable UUID representationId) {
        return ResponseEntity.ok(representationService.reject(currentUser, representationId));
    }

    @PostMapping("/representations/{representationId}/end")
    public ResponseEntity<RepresentationResponse> end(CurrentUser currentUser,
                                                      @PathVariable UUID representationId) {
        return ResponseEntity.ok(representationService.end(currentUser, representationId));
    }
}
