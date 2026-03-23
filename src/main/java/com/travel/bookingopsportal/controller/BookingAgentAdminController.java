package com.travel.bookingopsportal.controller;

import com.travel.bookingopsportal.model.UserRole;
import com.travel.bookingopsportal.repository.BookingAgentAccountRepository;
import com.travel.bookingopsportal.service.BookingAgentService;
import com.travel.bookingopsportal.service.DistributedAccessPackageCache;
import com.travel.bookingopsportal.service.MemcachedResetTokenStore;
import com.travel.bookingopsportal.service.TokenVerificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/agents")
public class BookingAgentAdminController {

    private final BookingAgentService bookingAgentService;
    private final BookingAgentAccountRepository bookingAgentAccountRepository;
    private final MemcachedResetTokenStore memcachedResetTokenStore;
    private final TokenVerificationService tokenVerificationService;

    public BookingAgentAdminController(
            BookingAgentService bookingAgentService,
            BookingAgentAccountRepository bookingAgentAccountRepository,
            MemcachedResetTokenStore memcachedResetTokenStore,
            TokenVerificationService tokenVerificationService
    ) {
        this.bookingAgentService = bookingAgentService;
        this.bookingAgentAccountRepository = bookingAgentAccountRepository;
        this.memcachedResetTokenStore = memcachedResetTokenStore;
        this.tokenVerificationService = tokenVerificationService;
    }

    @GetMapping
    public String listAgents(@RequestParam(value = "message", required = false) String message, Model model) {
        var accounts = bookingAgentService.findAllAccounts();
        Map<String, String> resetTokenByEmail = new LinkedHashMap<>();
        Map<String, DistributedAccessPackageCache.AccessPackage> accessPackageByEmail = new LinkedHashMap<>();

        accounts.stream()
                .filter(account -> account.getRole() == UserRole.BOOKING_AGENT)
                .forEach(account -> {
                    resetTokenByEmail.put(account.getEmail(), memcachedResetTokenStore.currentToken(account.getEmail()));
                    tokenVerificationService.verifyAccessPackage(account.getEmail())
                            .ifPresent(accessPackage -> accessPackageByEmail.put(account.getEmail(), accessPackage));
                });

        model.addAttribute("agents", accounts.stream().filter(a -> a.getRole() == UserRole.BOOKING_AGENT).toList());
        model.addAttribute("isAdmin", true);
        model.addAttribute("resetTokenByEmail", resetTokenByEmail);
        model.addAttribute("accessPackageByEmail", accessPackageByEmail);
        model.addAttribute("message", message);
        return "agents/list";
    }

    @GetMapping("/new")
    public String createAgentForm(Model model) {
        model.addAttribute("isAdmin", true);
        return "agents/form";
    }

    @PostMapping
    public String createAgent(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String region,
            @RequestParam String password
    ) {
        bookingAgentService.createAccount(fullName, email, region, password);
        return "redirect:/admin/agents?message=Booking+agent+created";
    }

    @PostMapping("/{id}/issue-reset")
    public String issueReset(@PathVariable Long id) {
        BookingAgentService.ResetIssueResult result = bookingAgentService.issueResetToken(id);
        return "redirect:/admin/agents?message=Reset+issued+for+" + result.email();
    }

    @GetMapping("/{id}/reset")
    public String resetForm(@PathVariable Long id, Model model) {
        var account = bookingAgentAccountRepository.findById(id).orElseThrow();
        model.addAttribute("isAdmin", true);
        model.addAttribute("agent", account);
        model.addAttribute("currentResetToken", memcachedResetTokenStore.currentToken(account.getEmail()));
        return "agents/reset";
    }

    @PostMapping("/{id}/reset")
    public String resetAccess(
            @PathVariable Long id,
            @RequestParam String resetToken,
            @RequestParam String newPassword
    ) {
        boolean success = bookingAgentService.resetAccess(id, resetToken, newPassword);
        if (!success) {
            return "redirect:/admin/agents/" + id + "/reset?error=true";
        }
        return "redirect:/admin/agents?message=Access+reset+completed";
    }
}
