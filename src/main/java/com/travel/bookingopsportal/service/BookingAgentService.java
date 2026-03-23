package com.travel.bookingopsportal.service;

import com.travel.bookingopsportal.model.BookingAgentAccount;
import com.travel.bookingopsportal.model.UserRole;
import com.travel.bookingopsportal.repository.BookingAgentAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingAgentService {

    private final BookingAgentAccountRepository bookingAgentAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final DistributedAccessPackageCache distributedAccessPackageCache;
    private final MemcachedResetTokenStore memcachedResetTokenStore;

    public BookingAgentService(
            BookingAgentAccountRepository bookingAgentAccountRepository,
            PasswordEncoder passwordEncoder,
            DistributedAccessPackageCache distributedAccessPackageCache,
            MemcachedResetTokenStore memcachedResetTokenStore
    ) {
        this.bookingAgentAccountRepository = bookingAgentAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.distributedAccessPackageCache = distributedAccessPackageCache;
        this.memcachedResetTokenStore = memcachedResetTokenStore;
    }

    public List<BookingAgentAccount> findAllAccounts() {
        return bookingAgentAccountRepository.findAll();
    }

    public BookingAgentAccount createAccount(String fullName, String email, String region, String password) {
        BookingAgentAccount account = new BookingAgentAccount();
        account.setFullName(fullName);
        account.setEmail(email.toLowerCase());
        account.setRegion(region);
        account.setRole(UserRole.BOOKING_AGENT);
        account.setPassword(passwordEncoder.encode(password));
        account.setActive(true);
        account.setCreatedAt(LocalDateTime.now());
        BookingAgentAccount saved = bookingAgentAccountRepository.save(account);
        String temporaryPassword = "tmp-" + UUID.randomUUID().toString().substring(0, 12);
        distributedAccessPackageCache.storeAccessPackage(saved.getEmail(), password, temporaryPassword);
        return saved;
    }

    public ResetIssueResult issueResetToken(Long accountId) {
        BookingAgentAccount account = bookingAgentAccountRepository.findById(accountId).orElseThrow();
        String resetToken = "rst-" + UUID.randomUUID();
        String temporaryPassword = "tmp-" + UUID.randomUUID().toString().substring(0, 12);
        memcachedResetTokenStore.storeResetToken(account.getEmail(), resetToken);
        distributedAccessPackageCache.updateTemporaryPassword(account.getEmail(), temporaryPassword);
        return new ResetIssueResult(account.getEmail(), resetToken, temporaryPassword);
    }

    public boolean resetAccess(Long accountId, String resetToken, String newPassword) {
        BookingAgentAccount account = bookingAgentAccountRepository.findById(accountId).orElseThrow();
        if (!memcachedResetTokenStore.validateToken(account.getEmail(), resetToken)) {
            return false;
        }
        account.setPassword(passwordEncoder.encode(newPassword));
        bookingAgentAccountRepository.save(account);
        String temporaryPassword = "tmp-" + UUID.randomUUID().toString().substring(0, 12);
        distributedAccessPackageCache.storeAccessPackage(account.getEmail(), newPassword, temporaryPassword);
        memcachedResetTokenStore.removeToken(account.getEmail());
        return true;
    }

    public record ResetIssueResult(String email, String resetToken, String temporaryPassword) {
    }
}
