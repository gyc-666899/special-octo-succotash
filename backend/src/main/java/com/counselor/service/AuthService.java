package com.counselor.service;

import com.counselor.dto.LoginRequest;
import com.counselor.dto.RegisterRequest;

import java.util.Map;

public interface AuthService {
    Map<String, Object> login(LoginRequest request);

    Map<String, Object> register(RegisterRequest request);
}
