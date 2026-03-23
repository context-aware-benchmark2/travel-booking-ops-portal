package com.travel.bookingopsportal.service;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TokenVerificationService {

    private final RedisAccessTokenStore redisAccessTokenStore;
    private final MemcachedResetTokenStore memcachedResetTokenStore;
    private final SessionStateService sessionStateService;
    private final DistributedAccessPackageCache distributedAccessPackageCache;

    public TokenVerificationService(
            RedisAccessTokenStore redisAccessTokenStore,
            MemcachedResetTokenStore memcachedResetTokenStore,
            SessionStateService sessionStateService,
            DistributedAccessPackageCache distributedAccessPackageCache
    ) {
        this.redisAccessTokenStore = redisAccessTokenStore;
        this.memcachedResetTokenStore = memcachedResetTokenStore;
        this.sessionStateService = sessionStateService;
        this.distributedAccessPackageCache = distributedAccessPackageCache;
    }

    public boolean verifyAccessToken(String email) {
        return redisAccessTokenStore.hasToken(email);
    }

    public boolean verifyAccessToken(String email, String presentedAccessToken) {
        return redisAccessTokenStore.matchesToken(email, presentedAccessToken);
    }

    public boolean verifySessionToken(String email) {
        return sessionStateService.isSessionValid(email);
    }

    public boolean verifySessionToken(String email, String presentedSessionToken) {
        return sessionStateService.matchesSessionToken(email, presentedSessionToken);
    }

    public boolean verifyResetToken(String email, String resetToken) {
        return memcachedResetTokenStore.validateToken(email, resetToken);
    }

    public Optional<DistributedAccessPackageCache.AccessPackage> verifyAccessPackage(String email) {
        return distributedAccessPackageCache.getAccessPackage(email);
    }
}
