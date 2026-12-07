package com.intellispend.auth.service;

import java.util.List;

import com.intellispend.auth.dto.ChangePasswordRequest;
import com.intellispend.auth.dto.UpdateUserRequest;
import com.intellispend.auth.dto.UserResponse;

public interface UserService {

    UserResponse getById(Long userId);

    List<UserResponse> getAllUsers();

    UserResponse updateProfile(Long userId, UpdateUserRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    void deleteUser(Long userId);
}
