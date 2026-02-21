package com.management.bank.bankmanagement.serviceimpl;

import com.management.bank.bankmanagement.dto.LoginRequest;
import com.management.bank.bankmanagement.dto.LoginResponse;
import com.management.bank.bankmanagement.entity.User;
import com.management.bank.bankmanagement.repository.UserRepository;
import com.management.bank.bankmanagement.security.JwtUtil;
import com.management.bank.bankmanagement.service.AuthService;
import com.management.bank.bankmanagement.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private SessionService sessionService;
    
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        if (!user.getActive()) {
            throw new RuntimeException("Account is inactive");
        }
        String sessionId = sessionService.createSession(user.getUsername());
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), sessionId);
        return new LoginResponse(token, sessionId, user.getUsername(), user.getRole().name());
    }
    public void logout(String username) {
        sessionService.invalidateSession(username);
    }
}
