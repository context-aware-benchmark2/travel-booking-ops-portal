package com.travel.bookingopsportal.controller;

import com.travel.bookingopsportal.config.AuthChallengeState;
import com.travel.bookingopsportal.service.RedisAccessTokenStore;
import com.travel.bookingopsportal.service.SessionStateService;
import com.travel.bookingopsportal.service.TokenVerificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthFlowController {

    private final SessionStateService sessionStateService;
    private final RedisAccessTokenStore redisAccessTokenStore;
    private final TokenVerificationService tokenVerificationService;

    public AuthFlowController(
            SessionStateService sessionStateService,
            RedisAccessTokenStore redisAccessTokenStore,
            TokenVerificationService tokenVerificationService
    ) {
        this.sessionStateService = sessionStateService;
        this.redisAccessTokenStore = redisAccessTokenStore;
        this.tokenVerificationService = tokenVerificationService;
    }

    @GetMapping("/auth/session-token")
    public String validateSessionToken(Authentication authentication, HttpSession session) {
        String email = authentication.getName();
        String presentedSessionToken = sessionStateService.getSessionToken(email);
        if (presentedSessionToken == null || !tokenVerificationService.verifySessionToken(email, presentedSessionToken)) {
            return "redirect:/login?error=true";
        }
        session.setAttribute(AuthChallengeState.SESSION_TOKEN_VALIDATED_ATTR, true);
        return "redirect:/auth/access-token";
    }

    @GetMapping("/auth/access-token")
    public String validateAccessToken(Authentication authentication, HttpSession session) {
        boolean sessionValidated = Boolean.TRUE.equals(session.getAttribute(AuthChallengeState.SESSION_TOKEN_VALIDATED_ATTR));
        if (!sessionValidated) {
            return "redirect:/auth/session-token";
        }

        String email = authentication.getName();
        String presentedAccessToken = redisAccessTokenStore.getToken(email);
        if (presentedAccessToken == null || !tokenVerificationService.verifyAccessToken(email, presentedAccessToken)) {
            return "redirect:/login?error=true";
        }

        session.setAttribute(AuthChallengeState.ACCESS_TOKEN_VALIDATED_ATTR, true);
        return "redirect:/dashboard";
    }
}
