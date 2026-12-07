package com.intellispend.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private static final String SECRET = "intellispend-test-secret-key-with-sufficient-length-2026";

    @Test
    void generateAndParseValidToken() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3_600_000L);
        String token = provider.generateToken(42L, "alice@intellispend.ai", List.of("ROLE_USER"));

        Optional<AuthenticatedUser> parsed = provider.parseToken(token);
        assertThat(parsed).isPresent();
        assertThat(parsed.get().userId()).isEqualTo(42L);
        assertThat(parsed.get().email()).isEqualTo("alice@intellispend.ai");
        assertThat(parsed.get().roles()).containsExactly("ROLE_USER");
    }

    @Test
    void expiredTokenReturnsEmpty() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, -1_000L);
        String token = provider.generateToken(7L, "expired@intellispend.ai", List.of("ROLE_USER"));

        assertThat(provider.parseToken(token)).isEmpty();
    }

    @Test
    void tamperedTokenReturnsEmpty() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3_600_000L);
        String token = provider.generateToken(7L, "bob@intellispend.ai", List.of("ROLE_USER"));
        String tampered = token.substring(0, token.length() - 4) + "XXXX";

        assertThat(provider.parseToken(tampered)).isEmpty();
    }

    @Test
    void blankOrShortSecretThrows() {
        assertThatThrownBy(() -> new JwtTokenProvider("  ", 3_600_000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new JwtTokenProvider("too-short-secret", 3_600_000L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
