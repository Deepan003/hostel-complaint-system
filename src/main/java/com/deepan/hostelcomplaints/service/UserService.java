package com.deepan.hostelcomplaints.service;

import com.deepan.hostelcomplaints.dto.RegisterRequest;
import com.deepan.hostelcomplaints.dto.UserResponse;
import com.deepan.hostelcomplaints.exception.BadRequestException;
import com.deepan.hostelcomplaints.model.AppUser;
import com.deepan.hostelcomplaints.model.Role;
import com.deepan.hostelcomplaints.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for users. Controllers stay thin and call services;
 * services talk to repositories. This "layered" design keeps each class focused.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection: Spring passes in the beans this class needs
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Self-registration is only for students. Wardens are created by the admin/seed data. */
    @Transactional
    public UserResponse registerStudent(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email is already registered");
        }
        AppUser student = new AppUser(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()), // hash the password before saving
                Role.STUDENT,
                request.roomNumber().trim()
        );
        return UserResponse.from(userRepository.save(student));
    }
}
