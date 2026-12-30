package io.github.kosmaliczi.songover.media.upload.application;

import io.github.kosmaliczi.songover.media.api.MediaOwnerType;
import io.github.kosmaliczi.songover.media.spi.MediaOwnerPolicy;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
class MediaOwnerPolicies {

    private final Map<MediaOwnerType, MediaOwnerPolicy> policies = new EnumMap<>(MediaOwnerType.class);

    MediaOwnerPolicies(List<MediaOwnerPolicy> policies) {
        policies.forEach(policy -> {
            if (this.policies.put(policy.ownerType(), policy) != null) {
                throw new IllegalStateException("More than one media owner policy for " + policy.ownerType());
            }
        });
    }

    MediaOwnerPolicy forType(MediaOwnerType ownerType) {
        MediaOwnerPolicy policy = policies.get(ownerType);
        if (policy == null) {
            throw new IllegalStateException("No media owner policy for " + ownerType);
        }
        return policy;
    }
}
