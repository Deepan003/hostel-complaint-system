package com.deepan.hostelcomplaints.dto;

import com.deepan.hostelcomplaints.model.ComplaintCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** JSON body for POST /api/complaints. */
public record CreateComplaintRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Size(max = 1000) String description,
        @NotNull ComplaintCategory category
) {
}
