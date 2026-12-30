package io.github.kosmaliczi.songover.media.processing.application;

import io.github.kosmaliczi.songover.media.asset.domain.model.RenditionKind;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioMetadata;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioProber;
import io.github.kosmaliczi.songover.media.infrastructure.audio.AudioTranscoder;
import io.github.kosmaliczi.songover.media.infrastructure.audio.TranscodedAudio;
import io.github.kosmaliczi.songover.media.infrastructure.audio.WaveformGenerator;
import io.github.kosmaliczi.songover.media.infrastructure.storage.AudioStorage;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class AudioPipeline {

    private final ProcessingSlots processingSlots;
    private final AudioStorage audioStorage;
    private final AudioProber audioProber;
    private final AudioTranscoder audioTranscoder;
    private final WaveformGenerator waveformGenerator;

    ProcessedAudio process(Upload upload) {
        return processingSlots.run(upload.getId(),
                () -> audioStorage.withLocalCopy(upload.getObjectKey(), source -> process(upload, source)));
    }

    private ProcessedAudio process(Upload upload, Path source) {
        AudioMetadata metadata = audioProber.probe(source);
        Path workDirectory = createWorkDirectory();
        try {
            Path streamFile = workDirectory.resolve("stream.m4a");
            TranscodedAudio stream = audioTranscoder.transcode(source, streamFile);
            byte[] waveform = waveformGenerator.generate(source, workDirectory);
            return new ProcessedAudio(metadata, stream.sourceLoudness(), List.of(
                    storeStream(upload, stream, streamFile),
                    storeWaveform(upload, waveform)));
        } finally {
            delete(workDirectory);
        }
    }

    private StoredFile storeStream(Upload upload, TranscodedAudio stream, Path file) {
        String objectKey = upload.getAsset().streamKey(upload.getId());
        audioStorage.putFile(objectKey, stream.contentType(), file);
        return new StoredFile(RenditionKind.STREAM, objectKey,
                stream.contentType(), stream.bitrateKbps(), stream.sizeBytes());
    }

    private StoredFile storeWaveform(Upload upload, byte[] waveform) {
        String objectKey = upload.getAsset().waveformKey(upload.getId());
        audioStorage.putObject(objectKey, WaveformGenerator.CONTENT_TYPE,
                waveform.length, new ByteArrayInputStream(waveform));
        return new StoredFile(RenditionKind.WAVEFORM, objectKey,
                WaveformGenerator.CONTENT_TYPE, null, waveform.length);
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
