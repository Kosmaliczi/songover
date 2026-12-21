package io.github.kosmaliczi.songover.media.upload.api;

import io.github.kosmaliczi.songover.common.exception.GlobalExceptionHandler;
import io.github.kosmaliczi.songover.media.upload.application.UploadProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
class UploadExceptionHandler {

    private final UploadProperties properties;

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        log.warn("Upload too large: {}", ex.getMessage());
        return GlobalExceptionHandler.problem(HttpStatus.CONTENT_TOO_LARGE, "uploadTooLarge", properties.maxSizeExceededMessage());
    }
}
