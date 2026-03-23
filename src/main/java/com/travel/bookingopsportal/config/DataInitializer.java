package com.travel.bookingopsportal.config;

import com.travel.bookingopsportal.model.BookingAgentAccount;
import com.travel.bookingopsportal.model.BookingNotice;
import com.travel.bookingopsportal.model.NoticeVisibility;
import com.travel.bookingopsportal.model.OperationsAnnouncement;
import com.travel.bookingopsportal.model.UserRole;
import com.travel.bookingopsportal.repository.BookingAgentAccountRepository;
import com.travel.bookingopsportal.repository.BookingNoticeRepository;
import com.travel.bookingopsportal.repository.OperationsAnnouncementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final BookingAgentAccountRepository bookingAgentAccountRepository;
    private final BookingNoticeRepository bookingNoticeRepository;
    private final OperationsAnnouncementRepository operationsAnnouncementRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            BookingAgentAccountRepository bookingAgentAccountRepository,
            BookingNoticeRepository bookingNoticeRepository,
            OperationsAnnouncementRepository operationsAnnouncementRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.bookingAgentAccountRepository = bookingAgentAccountRepository;
        this.bookingNoticeRepository = bookingNoticeRepository;
        this.operationsAnnouncementRepository = operationsAnnouncementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (bookingAgentAccountRepository.count() == 0) {
            bookingAgentAccountRepository.save(createAccount(
                    "Maya Thompson",
                    "admin@travelops.local",
                    UserRole.ADMINISTRATOR,
                    "Global Operations",
                    "AdminPass!23"
            ));
            bookingAgentAccountRepository.save(createAccount(
                    "Liam Harper",
                    "agent.one@travelops.local",
                    UserRole.BOOKING_AGENT,
                    "EMEA Desk",
                    "AgentPass!23"
            ));
            bookingAgentAccountRepository.save(createAccount(
                    "Nora Patel",
                    "agent.two@travelops.local",
                    UserRole.BOOKING_AGENT,
                    "APAC Desk",
                    "AgentPass!23"
            ));
        }

        if (bookingNoticeRepository.count() == 0) {
            bookingNoticeRepository.save(createNotice(
                    "Weekend Flight Rebooking Priority",
                    "Flight Operations",
                    "Review premium and business class rebooking queue before 09:00 UTC.",
                    NoticeVisibility.ALL,
                    "Use the queue board and mark each completed case with operations tag WFR."
            ));
            bookingNoticeRepository.save(createNotice(
                    "Agency Access Cycle Update",
                    "Access Management",
                    "Administrator rotation for reset validation now runs twice daily.",
                    NoticeVisibility.ADMINISTRATOR_ONLY,
                    "Use the new review cadence at 10:00 and 16:00 local time for account reset handoff."
            ));
            bookingNoticeRepository.save(createNotice(
                    "Corporate Fare Class Alignment",
                    "Booking Guidance",
                    "Apply Q2 fare class mapping for managed corporate accounts.",
                    NoticeVisibility.AGENT_ONLY,
                    "For managed accounts, apply fare class matrix release 2.4 in all new itineraries."
            ));
        }

        if (operationsAnnouncementRepository.count() == 0) {
            operationsAnnouncementRepository.save(createAnnouncement(
                    "System Window",
                    "Booking sync latency may increase between 01:00 and 01:20 UTC."
            ));
            operationsAnnouncementRepository.save(createAnnouncement(
                    "Policy Update",
                    "Use region owner approval for any same-day ticket transfer."
            ));
        }
    }

    private BookingAgentAccount createAccount(String fullName, String email, UserRole role, String region, String password) {
        BookingAgentAccount account = new BookingAgentAccount();
        account.setFullName(fullName);
        account.setEmail(email.toLowerCase());
        account.setRole(role);
        account.setPassword(passwordEncoder.encode(password));
        account.setActive(true);
        account.setRegion(region);
        account.setCreatedAt(LocalDateTime.now());
        return account;
    }

    private BookingNotice createNotice(
            String title,
            String category,
            String summary,
            NoticeVisibility visibility,
            String content
    ) {
        BookingNotice notice = new BookingNotice();
        notice.setTitle(title);
        notice.setCategory(category);
        notice.setSummary(summary);
        notice.setVisibility(visibility);
        notice.setContent(content);
        notice.setPublishedBy("Operations Office");
        notice.setCreatedAt(LocalDateTime.now());
        return notice;
    }

    private OperationsAnnouncement createAnnouncement(String title, String message) {
        OperationsAnnouncement announcement = new OperationsAnnouncement();
        announcement.setTitle(title);
        announcement.setMessage(message);
        announcement.setCreatedAt(LocalDateTime.now());
        return announcement;
    }
}
