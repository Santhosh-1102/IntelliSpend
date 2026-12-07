package com.intellispend.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.intellispend.auth.dto.AuthResponse;
import com.intellispend.auth.dto.LoginRequest;
import com.intellispend.auth.dto.RegisterRequest;
import com.intellispend.auth.entity.UserAccount;
import com.intellispend.auth.repository.UserAccountRepository;
import com.intellispend.common.exception.DuplicateResourceException;
import com.intellispend.common.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserAccountRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtTokenProvider = new JwtTokenProvider("unit-test-secret-key-for-auth-service-2026-min32", 3_600_000L);
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtTokenProvider);
    }

    @Test
    void registerHashesPasswordAndIssuesJwt() {
        RegisterRequest request = new RegisterRequest(
                "Aarav Sharma",
                "Aarav@Example.com",
                "StrongPass123!",
                new BigDecimal("65000.00"),
                "INR"
        );
        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(userRepository.save(any(UserAccount.class))).thenAnswer(inv -> {
            UserAccount saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        AuthResponse response = authService.register(request);

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.user().id()).isEqualTo(10L);
        assertThat(response.user().email()).isEqualTo("aarav@example.com");
        assertThat(jwtTokenProvider.parseToken(response.accessToken())).isPresent();
    }

    @Test
    void registerThrowsOnDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("User", "dup@example.com", "StrongPass123!", null, null);
        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void loginRejectsWrongPassword() {
        UserAccount entity = new UserAccount();
        entity.setId(1L);
        entity.setEmail("user@example.com");
        entity.setName("User");
        entity.setPasswordHash(passwordEncoder.encode("CorrectPass123!"));
        entity.setActive(true);

        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> authService.login(new LoginRequest("user@example.com", "WrongPass!")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
