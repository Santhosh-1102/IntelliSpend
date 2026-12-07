package com.intellispend.auth.service;

import com.intellispend.auth.dto.AuthResponse;
import com.intellispend.auth.dto.LoginRequest;
import com.intellispend.auth.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
