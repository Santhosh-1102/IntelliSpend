package com.intellispend.auth.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.auth.dto.ChangePasswordRequest;
import com.intellispend.auth.dto.UpdateUserRequest;
import com.intellispend.auth.dto.UserResponse;
import com.intellispend.auth.entity.UserAccount;
import com.intellispend.auth.repository.UserAccountRepository;
import com.intellispend.auth.service.UserMapper;
import com.intellispend.auth.service.UserService;
import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.common.exception.ResourceNotFoundException;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long userId) {
        return UserMapper.toResponse(findUserOrThrow(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateUserRequest request) {
        UserAccount user = findUserOrThrow(userId);
        user.setName(request.name().trim());
        if (request.monthlyIncome() != null) {
            user.setMonthlyIncome(request.monthlyIncome());
        }
        if (request.currency() != null) {
            user.setCurrency(request.currency());
        }
        UserAccount updated = userRepository.save(user);
        log.info("Updated profile for user id={}", userId);
        return UserMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        UserAccount user = findUserOrThrow(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password does not match");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw new BusinessRuleException("New password must be different from current password");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        log.info("Changed password for user id={}", userId);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        UserAccount user = findUserOrThrow(userId);
        userRepository.delete(user);
        log.info("Deleted user id={}", userId);
    }

    private UserAccount findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
