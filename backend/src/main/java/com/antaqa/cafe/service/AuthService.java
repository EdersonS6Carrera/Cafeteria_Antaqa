package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.LoginRequest;
import com.antaqa.cafe.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    void seedInitialAdmin();
}
