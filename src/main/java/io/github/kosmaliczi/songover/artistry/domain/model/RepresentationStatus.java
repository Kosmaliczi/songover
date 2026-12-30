package io.github.kosmaliczi.songover.artistry.domain.model;

public enum RepresentationStatus {
    PENDING,
    ACTIVE,
    REJECTED,
    ENDED;

    public boolean canTransitionTo(RepresentationStatus target) {
        return switch (this) {
            case PENDING -> target == ACTIVE || target == REJECTED || target == ENDED;
            case ACTIVE -> target == ENDED;
            case REJECTED, ENDED -> false;
        };
    }
}
