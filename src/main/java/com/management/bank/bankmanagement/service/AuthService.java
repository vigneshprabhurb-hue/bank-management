package com.management.bank.bankmanagement.service;

import com.management.bank.bankmanagement.dto.LoginRequest;
import com.management.bank.bankmanagement.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);

    void logout(String token);
}
