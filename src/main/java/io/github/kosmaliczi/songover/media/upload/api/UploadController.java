package io.github.kosmaliczi.songover.media.upload.api;

import io.github.kosmaliczi.songover.media.upload.api.dto.UploadRequest;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadResponse;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadUrlResponse;
import io.github.kosmaliczi.songover.media.upload.application.UploadService;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaOwner;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/tracks/{trackId}/uploads")
    public ResponseEntity<UploadUrlResponse> createUpload(CurrentUser currentUser,
                                                          @PathVariable UUID trackId,
                                                          @Valid @RequestBody UploadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(uploadService.createUpload(currentUser, MediaOwner.catalogTrack(trackId), request));
    }

    @PostMapping(value = "/tracks/{trackId}/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseEntity<UploadResponse> uploadAudio(CurrentUser currentUser,
                                                      @PathVariable UUID trackId,
                                                      @RequestPart("file") MultipartFile file) throws IOException {
        UploadResponse response;
        try (InputStream content = file.getInputStream()) {
            response = uploadService.uploadFile(
                    currentUser, MediaOwner.catalogTrack(trackId), file.getOriginalFilename(),
                    file.getSize(), content);
        }
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/uploads/{uploadId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.accepted().location(location).body(response);
    }

    @PostMapping("/uploads/{uploadId}/complete")
    public ResponseEntity<UploadResponse> completeUpload(CurrentUser currentUser, @PathVariable UUID uploadId) {
        return ResponseEntity.ok(uploadService.completeUpload(currentUser, uploadId));
    }

    @GetMapping("/uploads/{uploadId}")
    public ResponseEntity<UploadResponse> getUploadById(CurrentUser currentUser, @PathVariable UUID uploadId) {
        return ResponseEntity.ok(uploadService.getUploadById(currentUser, uploadId));
    }
}