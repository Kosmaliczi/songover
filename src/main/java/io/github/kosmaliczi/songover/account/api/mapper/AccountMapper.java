package io.github.kosmaliczi.songover.account.api.mapper;

import io.github.kosmaliczi.songover.account.api.dto.AccountResponse;
import io.github.kosmaliczi.songover.account.domain.model.Account;
import io.github.kosmaliczi.songover.common.security.UserRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "roles", source = "roles")
    AccountResponse toResponse(Account account, Set<UserRole> roles);
}
