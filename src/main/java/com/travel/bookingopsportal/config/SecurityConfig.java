package com.travel.bookingopsportal.config;

import com.travel.bookingopsportal.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthService authService,
            CustomUserDetailsService customUserDetailsService,
            TokenChallengeFlowFilter tokenChallengeFlowFilter
    ) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/login", "/h2-console/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMINISTRATOR")
                        .requestMatchers("/dashboard", "/notices/**", "/auth/**").hasAnyRole("ADMINISTRATOR", "BOOKING_AGENT")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            authService.handleSuccessfulLogin(authentication.getName());
                            request.getSession(true).removeAttribute(AuthChallengeState.SESSION_TOKEN_VALIDATED_ATTR);
                            request.getSession(true).removeAttribute(AuthChallengeState.ACCESS_TOKEN_VALIDATED_ATTR);
                            response.sendRedirect("/auth/session-token");
                        })
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .addLogoutHandler((request, response, authentication) -> {
                            if (authentication != null) {
                                authService.handleLogout(authentication.getName());
                            }
                        })
                        .permitAll()
                )
                .authenticationProvider(authenticationProvider(customUserDetailsService))
                .addFilterAfter(tokenChallengeFlowFilter, UsernamePasswordAuthenticationFilter.class)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService customUserDetailsService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
