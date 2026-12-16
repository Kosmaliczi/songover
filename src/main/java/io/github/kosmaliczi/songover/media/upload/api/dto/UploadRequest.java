package io.github.kosmaliczi.songover.media.upload.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UploadRequest(
        @NotBlank(message = "Content type is required")
        String contentType,

        @NotNull(message = "File size is required")
        @Positive(message = "File size must be greater than 0")
        Long sizeBytes
) {
}