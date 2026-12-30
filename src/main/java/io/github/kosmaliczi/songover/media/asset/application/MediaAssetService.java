package io.github.kosmaliczi.songover.media.asset.application;

import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.media.api.MediaOwner;
import io.github.kosmaliczi.songover.media.asset.domain.model.MediaAsset;
import io.github.kosmaliczi.songover.media.asset.domain.repository.MediaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MediaAssetService {

    private final MediaAssetRepository mediaAssetRepository;

    @Transactional
    public MediaAsset findOrCreate(CurrentUser currentUser, MediaOwner owner) {
        return mediaAssetRepository.findByOwnerTypeAndOwnerId(owner.type(), owner.id())
                .orElseGet(() -> {
                    mediaAssetRepository.insertIfAbsent(
                            owner.type().name(), owner.id(), storagePrefixOf(currentUser, owner));
                    return mediaAssetRepository.findByOwnerTypeAndOwnerId(owner.type(), owner.id()).orElseThrow();
                });
    }

    private String storagePrefixOf(CurrentUser currentUser, MediaOwner owner) {
        return switch (owner.type()) {
            case CATALOG_TRACK -> "catalog/" + owner.id() + "/";
            case PRIVATE_TRACK -> "private/" + currentUser.accountId() + "/" + owner.id() + "/";
        };
    }
}
