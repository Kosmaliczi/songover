package io.github.kosmaliczi.songover.common.security;

public record TokenIdentity(String subject, String displayName, String email, boolean admin) {
}
