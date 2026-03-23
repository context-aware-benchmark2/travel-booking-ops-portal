package com.travel.bookingopsportal.service;

import com.travel.bookingopsportal.model.BookingNotice;
import com.travel.bookingopsportal.model.NoticeVisibility;
import com.travel.bookingopsportal.model.UserRole;
import com.travel.bookingopsportal.repository.BookingNoticeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    private final BookingNoticeRepository bookingNoticeRepository;

    public NoticeService(BookingNoticeRepository bookingNoticeRepository) {
        this.bookingNoticeRepository = bookingNoticeRepository;
    }

    public List<BookingNotice> findVisibleNotices(UserRole role) {
        if (role == UserRole.ADMINISTRATOR) {
            return bookingNoticeRepository.findAllByOrderByCreatedAtDesc();
        }
        return bookingNoticeRepository.findByVisibilityInOrderByCreatedAtDesc(
                List.of(NoticeVisibility.ALL, NoticeVisibility.AGENT_ONLY)
        );
    }

    public BookingNotice findById(Long id) {
        return bookingNoticeRepository.findById(id).orElseThrow();
    }

    public BookingNotice save(BookingNotice notice, String publishedBy) {
        if (notice.getCreatedAt() == null) {
            notice.setCreatedAt(LocalDateTime.now());
        }
        notice.setPublishedBy(publishedBy);
        return bookingNoticeRepository.save(notice);
    }

    public void deleteById(Long id) {
        bookingNoticeRepository.deleteById(id);
    }

    public long countNotices() {
        return bookingNoticeRepository.count();
    }
}
