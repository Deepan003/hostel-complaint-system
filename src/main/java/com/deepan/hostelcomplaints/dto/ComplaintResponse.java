package com.deepan.hostelcomplaints.dto;

import com.deepan.hostelcomplaints.model.Complaint;
import com.deepan.hostelcomplaints.model.ComplaintCategory;
import com.deepan.hostelcomplaints.model.ComplaintStatus;

import java.time.Instant;

/**
 * What we send back to the client. We never return the entity directly:
 * that would leak things like the student's password hash.
 */
public record ComplaintResponse(
        Long id,
        String title,
        String description,
        ComplaintCategory category,
        ComplaintStatus status,
        String raisedBy,
        String roomNumber,
        String wardenNote,
        Instant createdAt,
        Instant updatedAt
) {
    public static ComplaintResponse from(Complaint c) {
        return new ComplaintResponse(
                c.getId(),
                c.getTitle(),
                c.getDescription(),
                c.getCategory(),
                c.getStatus(),
                c.getRaisedBy().getName(),
                c.getRaisedBy().getRoomNumber(),
                c.getWardenNote(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
