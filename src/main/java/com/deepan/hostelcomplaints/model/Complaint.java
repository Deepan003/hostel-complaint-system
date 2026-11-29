package com.deepan.hostelcomplaints.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * One complaint raised by a student. Maps to the "complaints" table.
 * Many complaints can belong to one student -> @ManyToOne relationship
 * (in SQL this becomes a foreign key column "raised_by_id").
 */
@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplaintCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplaintStatus status;

    // LAZY: the student row is loaded from the database only when we actually use it
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "raised_by_id")
    private AppUser raisedBy;

    @Column(length = 500)
    private String wardenNote; // e.g. "Electrician will visit tomorrow"

    private Instant createdAt;
    private Instant updatedAt;

    protected Complaint() {
    }

    public Complaint(String title, String description, ComplaintCategory category, AppUser raisedBy) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.raisedBy = raisedBy;
        this.status = ComplaintStatus.OPEN; // every new complaint starts as OPEN
    }

    /** Runs automatically just before the row is first inserted. */
    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    /** Runs automatically just before the row is updated. */
    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Changes the status, but only if the move is allowed.
     * The rule itself lives in ComplaintStatus.canMoveTo().
     */
    public void changeStatus(ComplaintStatus next, String note) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot change status from " + status + " to " + next);
        }
        this.status = next;
        if (note != null && !note.isBlank()) {
            this.wardenNote = note;
        }
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public ComplaintCategory getCategory() { return category; }
    public ComplaintStatus getStatus() { return status; }
    public AppUser getRaisedBy() { return raisedBy; }
    public String getWardenNote() { return wardenNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
