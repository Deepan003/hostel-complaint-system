package com.deepan.hostelcomplaints.dto;

import com.deepan.hostelcomplaints.model.AppUser;
import com.deepan.hostelcomplaints.model.Role;

/** Safe view of a user (no password). */
public record UserResponse(Long id, String name, String email, Role role, String roomNumber) {

    public static UserResponse from(AppUser u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getRoomNumber());
    }
}
