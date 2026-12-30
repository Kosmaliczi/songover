package io.github.kosmaliczi.songover.artistry.api.mapper;

import io.github.kosmaliczi.songover.artistry.api.dto.RepresentationResponse;
import io.github.kosmaliczi.songover.artistry.domain.model.Representation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RepresentationMapper {

    RepresentationResponse toResponse(Representation representation, String managerName);
}
