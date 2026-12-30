package io.github.kosmaliczi.songover.media.processing.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processing_job", schema = "media")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessingJob {

    @Id
    private UUID uploadId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProcessingStep step;

    @Column(nullable = false)
    private int attempts;

    @Column(nullable = false)
    private Instant availableAt;

    private Integer durationMs;

    @Version
    private Long version;

    public ProcessingJob(UUID uploadId) {
        this.uploadId = uploadId;
        this.step = ProcessingStep.VALIDATE;
        this.availableAt = Instant.now();
    }

    public void claim(Duration lease) {
        this.attempts++;
        this.availableAt = Instant.now().plus(lease);
    }

    public void validated(int durationMs) {
        this.durationMs = durationMs;
        advanceTo(ProcessingStep.TRANSCODE);
    }

    public void transcoded() {
        advanceTo(ProcessingStep.WAVEFORM);
    }

    public void retryAfter(Duration delay) {
        this.availableAt = Instant.now().plus(delay);
    }

    public void release() {
        this.attempts--;
        this.availableAt = Instant.now();
    }

    public boolean isSameClaimAs(ProcessingJob other) {
        return version.equals(other.version);
    }

    private void advanceTo(ProcessingStep next) {
        this.step = next;
        this.attempts = 0;
        this.availableAt = Instant.now();
    }
}
