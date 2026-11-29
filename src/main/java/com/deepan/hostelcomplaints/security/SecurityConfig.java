package com.deepan.hostelcomplaints.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Who is allowed to call which endpoint.
 *
 * Login uses HTTP Basic: every request sends "email:password" in the Authorization header.
 * It is simple and fine for a learning project (always use HTTPS in real life).
 * A natural next step is JWT tokens.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protection is for browser sessions with cookies; this is a stateless REST API
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/complaints").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/complaints/my").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/complaints", "/api/complaints/stats").hasRole("WARDEN")
                        .requestMatchers(HttpMethod.PATCH, "/api/complaints/*/status").hasRole("WARDEN")
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                // Don't create a server-side session; each request carries its own credentials
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    /** BCrypt turns "secret123" into a salted one-way hash, so stolen data doesn't reveal passwords. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
