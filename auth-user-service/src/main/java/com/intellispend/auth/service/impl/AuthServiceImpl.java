package com.intellispend.auth.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.auth.dto.AuthResponse;
import com.intellispend.auth.dto.LoginRequest;
import com.intellispend.auth.dto.RegisterRequest;
import com.intellispend.auth.entity.UserAccount;
import com.intellispend.auth.repository.UserAccountRepository;
import com.intellispend.auth.service.AuthService;
import com.intellispend.auth.service.UserMapper;
import com.intellispend.common.enums.Role;
import com.intellispend.common.exception.DuplicateResourceException;
import com.intellispend.common.security.JwtTokenProvider;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(
            UserAccountRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        UserAccount user = new UserAccount();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_USER);
        user.setMonthlyIncome(request.monthlyIncome() != null ? request.monthlyIncome() : BigDecimal.ZERO);
        user.setCurrency(request.currency() != null ? request.currency() : "INR");
        user.setActive(true);

        UserAccount saved = userRepository.save(user);
        log.info("Registered new user id={} email={}", saved.getId(), saved.getEmail());

        String token = jwtTokenProvider.generateToken(
                saved.getId(),
                saved.getEmail(),
                List.of(saved.getRole().name())
        );

        return new AuthResponse(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationMillis(),
                UserMapper.toResponse(saved)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        UserAccount user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail(),
                List.of(user.getRole().name())
        );
        log.info("User logged in id={}", user.getId());

        return new AuthResponse(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationMillis(),
                UserMapper.toResponse(user)
        );
    }
}
