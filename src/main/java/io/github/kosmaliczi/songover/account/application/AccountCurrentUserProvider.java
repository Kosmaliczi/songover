package io.github.kosmaliczi.songover.account.application;

import io.github.kosmaliczi.songover.account.domain.exception.AccountBlockedException;
import io.github.kosmaliczi.songover.account.domain.model.Account;
import io.github.kosmaliczi.songover.account.domain.model.AccountRole;
import io.github.kosmaliczi.songover.account.domain.repository.AccountRepository;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.github.kosmaliczi.songover.common.security.CurrentUserProvider;
import io.github.kosmaliczi.songover.common.security.TokenIdentity;
import io.github.kosmaliczi.songover.common.security.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
class AccountCurrentUserProvider implements CurrentUserProvider {

    private final AccountRepository accountRepository;
    private final AccountProvisioning accountProvisioning;

    @Override
    public CurrentUser provide(TokenIdentity identity) {
        String displayName = truncate(identity.displayName());
        Account account = accountRepository.findByIdpSubject(identity.subject())
                .filter(found -> found.hasProfile(displayName, identity.email()))
                .orElseGet(() -> accountProvisioning.registerOrSync(
                        identity.subject(), displayName, identity.email()));
        if (account.isBlocked()) {
            throw new AccountBlockedException(account.getId());
        }
        return new CurrentUser(account.getId(), rolesOf(account, identity.admin()));
    }

    private String truncate(String displayName) {
        return displayName.length() <= Account.MAX_DISPLAY_NAME_LENGTH
                ? displayName
                : displayName.substring(0, Account.MAX_DISPLAY_NAME_LENGTH);
    }

    private Set<UserRole> rolesOf(Account account, boolean admin) {
        Set<UserRole> roles = EnumSet.noneOf(UserRole.class);
        account.roles().forEach(role -> roles.add(toUserRole(role)));
        if (admin) {
            roles.add(UserRole.ADMIN);
        }
        return roles;
    }

    private UserRole toUserRole(AccountRole role) {
        return switch (role) {
            case ARTIST -> UserRole.ARTIST;
            case MANAGER -> UserRole.MANAGER;
        };
    }
}
