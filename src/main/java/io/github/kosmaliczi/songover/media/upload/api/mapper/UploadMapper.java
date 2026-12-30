package io.github.kosmaliczi.songover.media.upload.api.mapper;

import io.github.kosmaliczi.songover.media.upload.api.dto.UploadResponse;
import io.github.kosmaliczi.songover.media.upload.domain.model.Upload;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UploadMapper {

    @Mapping(target = "ownerType", source = "asset.ownerType")
    @Mapping(target = "trackId", source = "asset.ownerId")
    UploadResponse toResponse(Upload upload);
}