package com.travel.bookingopsportal.service;

import com.travel.bookingopsportal.model.OperationsAnnouncement;
import com.travel.bookingopsportal.repository.OperationsAnnouncementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementService {

    private final OperationsAnnouncementRepository operationsAnnouncementRepository;

    public AnnouncementService(OperationsAnnouncementRepository operationsAnnouncementRepository) {
        this.operationsAnnouncementRepository = operationsAnnouncementRepository;
    }

    public List<OperationsAnnouncement> findRecentAnnouncements() {
        return operationsAnnouncementRepository.findAllByOrderByCreatedAtDesc();
    }
}
