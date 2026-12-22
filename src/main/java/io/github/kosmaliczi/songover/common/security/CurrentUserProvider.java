package io.github.kosmaliczi.songover.common.security;

public interface CurrentUserProvider {

    CurrentUser provide(TokenIdentity identity);
}
