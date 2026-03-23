package com.travel.bookingopsportal.repository;

import com.travel.bookingopsportal.model.BookingAgentAccount;
import com.travel.bookingopsportal.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingAgentAccountRepository extends JpaRepository<BookingAgentAccount, Long> {

    Optional<BookingAgentAccount> findByEmail(String email);

    List<BookingAgentAccount> findByRole(UserRole role);
}
