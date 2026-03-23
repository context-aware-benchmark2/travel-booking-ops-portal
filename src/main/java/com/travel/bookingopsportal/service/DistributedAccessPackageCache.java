package com.travel.bookingopsportal.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DistributedAccessPackageCache {

    private final Map<String, AccessPackage> packageByEmail = new ConcurrentHashMap<>();

    public void storeAccessPackage(String email, String password, String temporaryPassword) {
        packageByEmail.put(email, new AccessPackage(email, password, temporaryPassword, LocalDateTime.now(), LocalDateTime.now()));
    }

    public void updateTemporaryPassword(String email, String temporaryPassword) {
        AccessPackage existing = packageByEmail.get(email);
        if (existing == null) {
            packageByEmail.put(email, new AccessPackage(email, null, temporaryPassword, LocalDateTime.now(), LocalDateTime.now()));
            return;
        }
        packageByEmail.put(email, new AccessPackage(email, existing.password(), temporaryPassword, existing.createdAt(), LocalDateTime.now()));
    }

    public Optional<AccessPackage> getAccessPackage(String email) {
        return Optional.ofNullable(packageByEmail.get(email));
    }

    public record AccessPackage(
            String email,
            String password,
            String temporaryPassword,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
    }
}
