package io.github.kosmaliczi.songover.catalog.album.application;

import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumPatchRequest;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumRequest;
import io.github.kosmaliczi.songover.catalog.album.api.dto.AlbumResponse;
import io.github.kosmaliczi.songover.common.pagination.PageQuery;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface AlbumService {

    Page<AlbumResponse> getAlbums(UUID artistId, PageQuery pageQuery);

    AlbumResponse getAlbumById(UUID albumId);

    AlbumResponse addAlbum(CurrentUser currentUser, AlbumRequest request);

    AlbumResponse patchAlbumById(CurrentUser currentUser, AlbumPatchRequest request, UUID albumId);

    void deleteAlbumById(CurrentUser currentUser, UUID albumId);
}