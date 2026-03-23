package com.travel.bookingopsportal.repository;

import com.travel.bookingopsportal.model.BookingNotice;
import com.travel.bookingopsportal.model.NoticeVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingNoticeRepository extends JpaRepository<BookingNotice, Long> {

    List<BookingNotice> findByVisibilityInOrderByCreatedAtDesc(List<NoticeVisibility> visibilities);

    List<BookingNotice> findAllByOrderByCreatedAtDesc();
}
