package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.upload.api.dto.UploadRequest;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadResponse;
import io.github.kosmaliczi.songover.media.upload.api.dto.UploadUrlResponse;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaOwner;

import java.io.InputStream;
import java.util.UUID;

public interface UploadService {

    UploadUrlResponse createUpload(CurrentUser currentUser, MediaOwner owner, UploadRequest request);

    UploadResponse completeUpload(CurrentUser currentUser, UUID uploadId);

    UploadResponse uploadFile(CurrentUser currentUser, MediaOwner owner, String filename,
                              long sizeBytes, InputStream content);

    UploadResponse getUploadById(CurrentUser currentUser, UUID uploadId);
}