package com.grocery.service;

import com.grocery.dto.request.LoginRequest;
import com.grocery.dto.request.RegisterRequest;
import com.grocery.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
