package com.travel.bookingopsportal.config;

import com.travel.bookingopsportal.service.TokenVerificationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TokenChallengeFlowFilter extends OncePerRequestFilter {

    private final TokenVerificationService tokenVerificationService;

    public TokenChallengeFlowFilter(TokenVerificationService tokenVerificationService) {
        this.tokenVerificationService = tokenVerificationService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (isExcluded(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        boolean sessionTokenValidated = session != null
                && Boolean.TRUE.equals(session.getAttribute(AuthChallengeState.SESSION_TOKEN_VALIDATED_ATTR));
        if (!sessionTokenValidated) {
            response.sendRedirect("/login?error=true");
            return;
        }

        boolean accessTokenValidated = Boolean.TRUE.equals(session.getAttribute(AuthChallengeState.ACCESS_TOKEN_VALIDATED_ATTR));
        if (!accessTokenValidated) {
            response.sendRedirect("/login?error=true");
            return;
        }

        String email = authentication.getName();
        boolean sessionTokenStillValid = tokenVerificationService.verifySessionToken(email);
        boolean accessTokenStillValid = tokenVerificationService.verifyAccessToken(email);
        if (!sessionTokenStillValid || !accessTokenStillValid) {
            response.sendRedirect("/login?error=true");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean isExcluded(String path) {
        return path.startsWith("/css/")
                || path.startsWith("/login")
                || path.startsWith("/logout")
                || path.startsWith("/h2-console")
                || path.startsWith("/auth/session-token")
                || path.startsWith("/auth/access-token")
                || path.startsWith("/error");
    }
}
