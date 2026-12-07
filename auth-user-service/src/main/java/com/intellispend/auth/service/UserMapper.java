package com.intellispend.auth.service;

import com.intellispend.auth.dto.UserResponse;
import com.intellispend.auth.entity.UserAccount;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(UserAccount user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getMonthlyIncome(),
                user.getCurrency(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
