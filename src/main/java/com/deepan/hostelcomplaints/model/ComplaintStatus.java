package com.deepan.hostelcomplaints.model;

/**
 * The life cycle of a complaint:
 *
 *   OPEN  --->  IN_PROGRESS  --->  RESOLVED
 *     \___________________________/^
 *
 * A complaint can only move forward. Once RESOLVED it cannot change.
 * Keeping this rule inside the enum means every part of the code uses the same rule.
 */
public enum ComplaintStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED;

    public boolean canMoveTo(ComplaintStatus next) {
        return switch (this) {
            case OPEN -> next == IN_PROGRESS || next == RESOLVED;
            case IN_PROGRESS -> next == RESOLVED;
            case RESOLVED -> false;
        };
    }
}
