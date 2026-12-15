package io.github.kosmaliczi.songover.media.upload.application;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "songover.upload")
public record UploadProperties(
        @NotNull DataSize maxSize
) {

    public String maxSizeExceededMessage() {
        return "File size must not exceed " + maxSize.toMegabytes() + " MB";
    }
}
