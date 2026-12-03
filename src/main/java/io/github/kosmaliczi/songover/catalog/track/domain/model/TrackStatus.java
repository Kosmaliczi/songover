package io.github.kosmaliczi.songover.catalog.track.domain.model;

public enum TrackStatus {
    DRAFT,
    PROCESSING,
    READY,
    FAILED,
    PUBLISHED,
    UNPUBLISHED,
    BLOCKED;

    public boolean canTransitionTo(TrackStatus target) {
        return switch (this) {
            case DRAFT, FAILED -> target == PROCESSING || target == BLOCKED;
            case PROCESSING -> target == READY || target == FAILED || target == BLOCKED;
            case READY, UNPUBLISHED -> target == PUBLISHED || target == BLOCKED;
            case PUBLISHED -> target == UNPUBLISHED || target == BLOCKED;
            case BLOCKED -> target == UNPUBLISHED;
        };
    }

    /**
     * A track can be deleted only while nobody depends on it yet: before it was ever published
     * and while no processing is running. Published tracks are unpublished instead, and blocked
     * tracks keep their moderation history.
     */
    public boolean isDeletable() {
        return this == DRAFT || this == READY || this == FAILED;
    }
}
