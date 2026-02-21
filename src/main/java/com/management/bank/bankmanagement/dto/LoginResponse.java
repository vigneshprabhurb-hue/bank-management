package com.management.bank.bankmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String sessionId;
    private String username;
    private String role;
}
