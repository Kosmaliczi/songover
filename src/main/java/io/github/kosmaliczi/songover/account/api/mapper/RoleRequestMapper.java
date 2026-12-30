package io.github.kosmaliczi.songover.account.api.mapper;

import io.github.kosmaliczi.songover.account.api.dto.RoleRequestResponse;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleRequestMapper {

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "displayName", source = "account.displayName")
    RoleRequestResponse toResponse(RoleRequest roleRequest);

    List<RoleRequestResponse> toResponseList(List<RoleRequest> roleRequests);
}
