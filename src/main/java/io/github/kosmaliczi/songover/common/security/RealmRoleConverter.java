package io.github.kosmaliczi.songover.common.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

class RealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String REALM_ACCESS_CLAIM = "realm_access";
    private static final String ROLES_KEY = "roles";
    private static final String ADMIN_REALM_ROLE = "admin";
    private static final GrantedAuthority ADMIN_AUTHORITY = new SimpleGrantedAuthority("ROLE_ADMIN");

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        return hasRealmRole(jwt, ADMIN_REALM_ROLE) ? List.of(ADMIN_AUTHORITY) : List.of();
    }

    private boolean hasRealmRole(Jwt jwt, String role) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap(REALM_ACCESS_CLAIM);
        if (realmAccess == null) {
            return false;
        }
        return realmAccess.get(ROLES_KEY) instanceof Collection<?> roles && roles.contains(role);
    }
}
