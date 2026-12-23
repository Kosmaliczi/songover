package io.github.kosmaliczi.songover.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@RequiredArgsConstructor
class CurrentUserFilter extends OncePerRequestFilter {

    static final String CURRENT_USER_ATTRIBUTE = CurrentUser.class.getName();

    private static final String NAME_CLAIM = "name";
    private static final String USERNAME_CLAIM = "preferred_username";
    private static final String EMAIL_CLAIM = "email";

    private final CurrentUserProvider currentUserProvider;
    private final HandlerExceptionResolver exceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken token) {
            try {
                request.setAttribute(CURRENT_USER_ATTRIBUTE, currentUserProvider.provide(identityOf(token)));
            } catch (RuntimeException ex) {
                exceptionResolver.resolveException(request, response, null, ex);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private TokenIdentity identityOf(JwtAuthenticationToken token) {
        Jwt jwt = token.getToken();
        boolean admin = token.getAuthorities().contains(RealmRoleConverter.ADMIN_AUTHORITY);
        return new TokenIdentity(jwt.getSubject(), displayNameOf(jwt), jwt.getClaimAsString(EMAIL_CLAIM), admin);
    }

    private String displayNameOf(Jwt jwt) {
        String name = jwt.getClaimAsString(NAME_CLAIM);
        if (StringUtils.hasText(name)) {
            return name;
        }
        String username = jwt.getClaimAsString(USERNAME_CLAIM);
        return StringUtils.hasText(username) ? username : jwt.getSubject();
    }
}
