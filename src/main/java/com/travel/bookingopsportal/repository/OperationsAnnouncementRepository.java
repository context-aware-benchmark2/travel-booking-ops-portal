package com.travel.bookingopsportal.repository;

import com.travel.bookingopsportal.model.OperationsAnnouncement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationsAnnouncementRepository extends JpaRepository<OperationsAnnouncement, Long> {

    List<OperationsAnnouncement> findAllByOrderByCreatedAtDesc();
}
