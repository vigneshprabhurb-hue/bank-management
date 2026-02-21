package com.management.bank.bankmanagement.serviceimpl;

import com.management.bank.bankmanagement.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    @Value("${session.timeout.minutes}")
    private Long sessionTimeout;
    
    private String getSessionKey(String username) {
        return "session:" + username;
    }
    
    public String createSession(String username) {
        String sessionId = UUID.randomUUID().toString();
        String key = getSessionKey(username);
        redisTemplate.delete(key);
        redisTemplate.opsForValue().set(key, sessionId, sessionTimeout, TimeUnit.MINUTES);
        
        return sessionId;
    }
    
    public boolean isSessionValid(String username, String sessionId) {
        String key = getSessionKey(username);
        String storedSessionId = redisTemplate.opsForValue().get(key);
        
        if (storedSessionId != null && storedSessionId.equals(sessionId)) {
            redisTemplate.expire(key, sessionTimeout, TimeUnit.MINUTES);
            return true;
        }
        
        return false;
    }
    
    public void invalidateSession(String username) {
        redisTemplate.delete(getSessionKey(username));
    }
}
