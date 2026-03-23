package com.travel.bookingopsportal.controller;

import com.travel.bookingopsportal.model.UserRole;
import com.travel.bookingopsportal.repository.BookingAgentAccountRepository;
import com.travel.bookingopsportal.service.AnnouncementService;
import com.travel.bookingopsportal.service.NoticeService;
import com.travel.bookingopsportal.service.RedisAccessTokenStore;
import com.travel.bookingopsportal.service.SessionStateService;
import com.travel.bookingopsportal.service.TokenVerificationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    private final NoticeService noticeService;
    private final BookingAgentAccountRepository bookingAgentAccountRepository;
    private final AnnouncementService announcementService;
    private final TokenVerificationService tokenVerificationService;
    private final RedisAccessTokenStore redisAccessTokenStore;
    private final SessionStateService sessionStateService;

    public DashboardController(
            NoticeService noticeService,
            BookingAgentAccountRepository bookingAgentAccountRepository,
            AnnouncementService announcementService,
            TokenVerificationService tokenVerificationService,
            RedisAccessTokenStore redisAccessTokenStore,
            SessionStateService sessionStateService
    ) {
        this.noticeService = noticeService;
        this.bookingAgentAccountRepository = bookingAgentAccountRepository;
        this.announcementService = announcementService;
        this.tokenVerificationService = tokenVerificationService;
        this.redisAccessTokenStore = redisAccessTokenStore;
        this.sessionStateService = sessionStateService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            @RequestParam(value = "message", required = false) String message,
            Model model
    ) {
        String email = authentication.getName();
        var account = bookingAgentAccountRepository.findByEmail(email).orElseThrow();

        model.addAttribute("displayName", account.getFullName());
        model.addAttribute("role", account.getRole().name());
        model.addAttribute("noticeCount", noticeService.countNotices());
        model.addAttribute("agentCount", bookingAgentAccountRepository.count());
        model.addAttribute("announcements", announcementService.findRecentAnnouncements());
        model.addAttribute("accessTokenVerified", tokenVerificationService.verifyAccessToken(email));
        model.addAttribute("sessionTokenVerified", tokenVerificationService.verifySessionToken(email));
        model.addAttribute("accessToken", redisAccessTokenStore.getToken(email));
        model.addAttribute("sessionToken", sessionStateService.getSessionToken(email));
        model.addAttribute("isAdmin", account.getRole() == UserRole.ADMINISTRATOR);
        model.addAttribute("message", message);
        return "dashboard";
    }
}
