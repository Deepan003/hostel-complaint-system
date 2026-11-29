package com.deepan.hostelcomplaints;

import com.deepan.hostelcomplaints.model.ComplaintStatus;
import org.junit.jupiter.api.Test;

import static com.deepan.hostelcomplaints.model.ComplaintStatus.IN_PROGRESS;
import static com.deepan.hostelcomplaints.model.ComplaintStatus.OPEN;
import static com.deepan.hostelcomplaints.model.ComplaintStatus.RESOLVED;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plain unit test: no Spring, no database. Checks the status rules only. */
class ComplaintStatusTest {

    @Test
    void complaintsCanOnlyMoveForward() {
        assertTrue(OPEN.canMoveTo(IN_PROGRESS));
        assertTrue(OPEN.canMoveTo(RESOLVED));
        assertTrue(IN_PROGRESS.canMoveTo(RESOLVED));

        assertFalse(IN_PROGRESS.canMoveTo(OPEN));
        assertFalse(OPEN.canMoveTo(OPEN));
    }

    @Test
    void resolvedComplaintsAreFinal() {
        for (ComplaintStatus next : ComplaintStatus.values()) {
            assertFalse(RESOLVED.canMoveTo(next));
        }
    }
}
