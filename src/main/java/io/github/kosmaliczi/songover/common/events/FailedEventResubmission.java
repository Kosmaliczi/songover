package io.github.kosmaliczi.songover.common.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Spring Modulith keeps an event whose listener threw as a failed publication, but on its own
 * tries it again only after a restart. This job tries such events again while the application
 * runs, waiting {@code minAge} between attempts and stopping after {@code maxAttempts}, so a
 * listener that fails for good does not run every minute forever.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(EventResubmissionProperties.class)
class FailedEventResubmission {

    private final FailedEventPublications failedEventPublications;
    private final EventResubmissionProperties properties;

    @Scheduled(
            fixedDelayString = "${songover.events.resubmission.interval}",
            initialDelayString = "${songover.events.resubmission.interval}")
    void resubmit() {
        log.debug("Resubmitting failed event publications");
        failedEventPublications.resubmit(ResubmissionOptions.defaults()
                .withMinAge(properties.minAge())
                .withFilter(publication -> publication.getCompletionAttempts() < properties.maxAttempts()));
    }
}
