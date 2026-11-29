package com.deepan.hostelcomplaints.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON body for POST /api/auth/register.
 * A record is a short way to write an immutable class with fields, constructor and getters.
 * The annotations are checked automatically because the controller uses @Valid.
 */
public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "must be at least 6 characters") String password,
        @NotBlank String roomNumber
) {
}
