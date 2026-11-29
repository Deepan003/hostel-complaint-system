package com.deepan.hostelcomplaints.dto;

import com.deepan.hostelcomplaints.model.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** JSON body for PATCH /api/complaints/{id}/status. The note is optional. */
public record UpdateStatusRequest(
        @NotNull ComplaintStatus status,
        @Size(max = 500) String note
) {
}
