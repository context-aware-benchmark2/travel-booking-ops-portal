package com.travel.bookingopsportal.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MemcachedResetTokenStore {

    private final Map<String, ResetTokenEntry> resetTokenByEmail = new ConcurrentHashMap<>();

    public void storeResetToken(String email, String resetToken) {
        resetTokenByEmail.put(email, new ResetTokenEntry(resetToken, LocalDateTime.now()));
    }

    public boolean validateToken(String email, String providedToken) {
        ResetTokenEntry entry = resetTokenByEmail.get(email);
        return entry != null && entry.resetToken().equals(providedToken);
    }

    public String currentToken(String email) {
        ResetTokenEntry entry = resetTokenByEmail.get(email);
        return entry == null ? null : entry.resetToken();
    }

    public void removeToken(String email) {
        resetTokenByEmail.remove(email);
    }

    public record ResetTokenEntry(String resetToken, LocalDateTime createdAt) {
    }
}
