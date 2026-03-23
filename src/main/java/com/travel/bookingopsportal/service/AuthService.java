package com.travel.bookingopsportal.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final RedisAccessTokenStore redisAccessTokenStore;
    private final SessionStateService sessionStateService;

    public AuthService(RedisAccessTokenStore redisAccessTokenStore, SessionStateService sessionStateService) {
        this.redisAccessTokenStore = redisAccessTokenStore;
        this.sessionStateService = sessionStateService;
    }

    public void handleSuccessfulLogin(String email) {
        String accessToken = "acc-" + UUID.randomUUID();
        String sessionToken = "sess-" + UUID.randomUUID();
        redisAccessTokenStore.storeToken(email, accessToken);
        sessionStateService.storeSessionToken(email, sessionToken);
    }

    public void handleLogout(String email) {
        redisAccessTokenStore.removeToken(email);
        sessionStateService.clearSessionState(email);
    }

}
