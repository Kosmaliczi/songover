package io.github.kosmaliczi.songover.media.infrastructure.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.function.Function;

@Slf4j
@Component
@RequiredArgsConstructor
public class AudioStorage {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties properties;

    public PresignedUpload createUploadUrl(String objectKey, String contentType, long sizeBytes) {
        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(properties.bucket())
                .key(objectKey)
                .contentType(contentType)
                .contentLength(sizeBytes)
                .build();

        PresignedPutObjectRequest presigned = s3Presigner.presignPutObject(request -> request
                .signatureDuration(properties.presignedUrlTtl())
                .putObjectRequest(objectRequest));

        return new PresignedUpload(presigned.url().toString(), presigned.expiration());
    }

    public void putObject(String objectKey, String contentType, long sizeBytes, InputStream content) {
        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(properties.bucket())
                .key(objectKey)
                .contentType(contentType)
                .contentLength(sizeBytes)
                .build();

        s3Client.putObject(objectRequest, RequestBody.fromInputStream(content, sizeBytes));
    }

    public void putFile(String objectKey, String contentType, Path file) {
        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(properties.bucket())
                .key(objectKey)
                .contentType(contentType)
                .build();
        s3Client.putObject(objectRequest, RequestBody.fromFile(file));
    }

    public void deleteObject(String objectKey) {
        s3Client.deleteObject(request -> request
                .bucket(properties.bucket())
                .key(objectKey));
    }

    public int deleteAllWithPrefix(String prefix) {
        int deleted = 0;
        for (S3Object object : s3Client.listObjectsV2Paginator(request -> request
                .bucket(properties.bucket())
                .prefix(prefix)).contents()) {
            deleteObject(object.key());
            deleted++;
        }
        return deleted;
    }

    public String createDownloadUrl(String objectKey) {
        PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(request -> request
                .signatureDuration(properties.presignedUrlTtl())
                .getObjectRequest(get -> get
                        .bucket(properties.bucket())
                        .key(objectKey)));

        return presigned.url().toString();
    }

    public <T> T withLocalCopy(String objectKey, Function<Path, T> action) {
        Path file;
        try {
            file = Files.createTempFile("songover-", ".audio");
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not create a temporary file for " + objectKey, ex);
        }
        try {
            try (InputStream content = s3Client.getObject(request -> request
                    .bucket(properties.bucket())
                    .key(objectKey))) {
                Files.copy(content, file, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new UncheckedIOException("Could not download " + objectKey, ex);
            }
            return action.apply(file);
        } finally {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ex) {
                log.warn("Could not delete temporary file {}", file, ex);
            }
        }
    }

    public Optional<Long> findObjectSize(String objectKey) {
        try {
            HeadObjectResponse response = s3Client.headObject(request -> request
                    .bucket(properties.bucket())
                    .key(objectKey));
            return Optional.of(response.contentLength());
        } catch (S3Exception ex) {
            if (ex.statusCode() == 404) {
                return Optional.empty();
            }
            throw ex;
        }
    }
}