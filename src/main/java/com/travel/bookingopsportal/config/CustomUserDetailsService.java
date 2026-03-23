package com.travel.bookingopsportal.config;

import com.travel.bookingopsportal.model.BookingAgentAccount;
import com.travel.bookingopsportal.repository.BookingAgentAccountRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final BookingAgentAccountRepository bookingAgentAccountRepository;

    public CustomUserDetailsService(BookingAgentAccountRepository bookingAgentAccountRepository) {
        this.bookingAgentAccountRepository = bookingAgentAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        BookingAgentAccount account = bookingAgentAccountRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException(email));

        return new User(
                account.getEmail(),
                account.getPassword(),
                account.isActive(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().name()))
        );
    }
}
