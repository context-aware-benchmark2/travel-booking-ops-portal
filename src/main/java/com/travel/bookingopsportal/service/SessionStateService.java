package com.travel.bookingopsportal.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionStateService {

    private final Map<String, String> sessionTokenByEmail = new ConcurrentHashMap<>();

    public void storeSessionToken(String email, String sessionToken) {
        sessionTokenByEmail.put(email, sessionToken);
    }

    public String getSessionToken(String email) {
        return sessionTokenByEmail.get(email);
    }

    public boolean isSessionValid(String email) {
        return sessionTokenByEmail.containsKey(email);
    }

    public boolean matchesSessionToken(String email, String presentedSessionToken) {
        String storedSessionToken = sessionTokenByEmail.get(email);
        return storedSessionToken != null && storedSessionToken.equals(presentedSessionToken);
    }

    public void clearSessionState(String email) {
        sessionTokenByEmail.remove(email);
    }
}
