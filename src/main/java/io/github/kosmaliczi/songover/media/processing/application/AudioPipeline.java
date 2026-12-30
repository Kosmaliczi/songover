package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.RenditionKind;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioProber;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioTranscoder;
import io.github.kosmaliczi.songover.media.infrastructure.audio.TranscodedAudio;
import io.github.kosmaliczi.songover.media.infrastructure.audio.WaveformGenerator;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.processing.domain.model.ProcessingJob;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import io.github.kosmaliczi.songover.media.upload.domain.repository.UploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BiFunction;

@Slf4j
@Component
@RequiredArgsConstructor
class AudioPipeline {

    private final UploadRepository uploadRepository;
    private final AudioStorage audioStorage;
    private final AudioProber audioProber;
    private final AudioTranscoder audioTranscoder;
    private final WaveformGenerator waveformGenerator;
    private final ProcessingResults processingResults;

    void run(ProcessingJob job) {
        Optional<Upload> found = uploadRepository.findWithAssetById(job.getUploadId());
        if (found.isEmpty()) {
            log.warn("Upload {} no longer exists, processing skipped", job.getUploadId());
            return;
        }
        Upload upload = found.get();
        boolean saved = switch (job.getStep()) {
            case VALIDATE -> validate(job, upload);
            case TRANSCODE -> transcode(job, upload);
            case WAVEFORM -> generateWaveform(job, upload);
        };
        if (saved) {
            log.info("Upload {} finished step {}", upload.getId(), job.getStep());
        } else {
            log.warn("Result of step {} for upload {} is outdated, discarded", job.getStep(), upload.getId());
        }
    }

    private boolean validate(ProcessingJob job, Upload upload) {
        return processingResults.saveValidated(job,
                audioStorage.withLocalCopy(upload.getObjectKey(), audioProber::probe));
    }

    private boolean transcode(ProcessingJob job, Upload upload) {
        String objectKey = upload.getAsset().streamKey(upload.getId());
        TranscodedAudio stream = withWorkDirectory(upload, (source, workDirectory) -> {
            Path target = workDirectory.resolve("stream.m4a");
            TranscodedAudio transcoded = audioTranscoder.transcode(source, target);
            audioStorage.putFile(objectKey, transcoded.contentType(), target);
            return transcoded;
        });
        StoredFile file = new StoredFile(RenditionKind.STREAM, objectKey,
                stream.contentType(), stream.bitrateKbps(), stream.sizeBytes());
        return keepOrRemove(file, processingResults.saveTranscoded(job, file, stream.sourceLoudness()), upload);
    }

    private boolean generateWaveform(ProcessingJob job, Upload upload) {
        String objectKey = upload.getAsset().waveformKey(upload.getId());
        byte[] waveform = withWorkDirectory(upload, waveformGenerator::generate);
        audioStorage.putObject(objectKey, WaveformGenerator.CONTENT_TYPE,
                waveform.length, new ByteArrayInputStream(waveform));
        StoredFile file = new StoredFile(RenditionKind.WAVEFORM, objectKey,
                WaveformGenerator.CONTENT_TYPE, null, waveform.length);
        return keepOrRemove(file, processingResults.saveWaveform(job, file), upload);
    }

    private boolean keepOrRemove(StoredFile file, boolean saved, Upload upload) {
        if (!saved && !uploadRepository.existsById(upload.getId())) {
            audioStorage.deleteObject(file.objectKey());
        }
        return saved;
    }

    private <T> T withWorkDirectory(Upload upload, BiFunction<Path, Path, T> action) {
        return audioStorage.withLocalCopy(upload.getObjectKey(), source -> {
            Path workDirectory = createWorkDirectory();
            try {
                return action.apply(source, workDirectory);
            } finally {
                delete(workDirectory);
            }
        });
    }

    private Path createWorkDirectory() {
        try {
            return Files.createTempDirectory("songover-");
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not create a temporary directory for processing", ex);
        }
    }

    private void delete(Path directory) {
        try {
            FileSystemUtils.deleteRecursively(directory);
        } catch (IOException ex) {
            log.warn("Could not delete temporary directory {}", directory, ex);
        }
    }
}
