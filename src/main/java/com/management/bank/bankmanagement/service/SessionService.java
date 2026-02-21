package com.management.bank.bankmanagement.service;

public interface SessionService {
    String createSession(String username);

    boolean isSessionValid(String username, String sessionId);

    void invalidateSession(String username);
}
