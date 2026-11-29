package com.deepan.hostelcomplaints;

import com.deepan.hostelcomplaints.dto.ComplaintResponse;
import com.deepan.hostelcomplaints.dto.UpdateStatusRequest;
import com.deepan.hostelcomplaints.exception.BadRequestException;
import com.deepan.hostelcomplaints.exception.ForbiddenException;
import com.deepan.hostelcomplaints.model.AppUser;
import com.deepan.hostelcomplaints.model.Complaint;
import com.deepan.hostelcomplaints.model.ComplaintCategory;
import com.deepan.hostelcomplaints.model.ComplaintStatus;
import com.deepan.hostelcomplaints.model.Role;
import com.deepan.hostelcomplaints.repository.ComplaintRepository;
import com.deepan.hostelcomplaints.repository.UserRepository;
import com.deepan.hostelcomplaints.service.ComplaintService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * Unit test for ComplaintService. The repositories are replaced by Mockito "mocks"
 * (fake objects we control), so this test runs without a database.
 */
@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private ComplaintService complaintService;

    private AppUser rahul;
    private AppUser priya;
    private Complaint fanComplaint;

    @BeforeEach
    void setUp() {
        rahul = user(1L, "Rahul", "rahul@test.com", Role.STUDENT);
        priya = user(2L, "Priya", "priya@test.com", Role.STUDENT);
        fanComplaint = new Complaint("Fan not working", "Ceiling fan stopped", ComplaintCategory.ELECTRICAL, rahul);
        ReflectionTestUtils.setField(fanComplaint, "id", 10L);
    }

    @Test
    void wardenCanMoveOpenComplaintToInProgress() {
        when(complaintRepository.findById(10L)).thenReturn(Optional.of(fanComplaint));

        ComplaintResponse result = complaintService.updateStatus(
                10L, new UpdateStatusRequest(ComplaintStatus.IN_PROGRESS, "Electrician coming tomorrow"));

        assertEquals(ComplaintStatus.IN_PROGRESS, result.status());
        assertEquals("Electrician coming tomorrow", result.wardenNote());
    }

    @Test
    void resolvedComplaintCannotBeReopened() {
        fanComplaint.changeStatus(ComplaintStatus.RESOLVED, null);
        when(complaintRepository.findById(10L)).thenReturn(Optional.of(fanComplaint));

        assertThrows(BadRequestException.class, () -> complaintService.updateStatus(
                10L, new UpdateStatusRequest(ComplaintStatus.OPEN, null)));
    }

    @Test
    void studentCannotSeeAnotherStudentsComplaint() {
        when(complaintRepository.findById(10L)).thenReturn(Optional.of(fanComplaint));
        when(userRepository.findByEmail("priya@test.com")).thenReturn(Optional.of(priya));

        assertThrows(ForbiddenException.class, () -> complaintService.getById(10L, "priya@test.com"));
    }

    @Test
    void ownerCanSeeTheirComplaint() {
        when(complaintRepository.findById(10L)).thenReturn(Optional.of(fanComplaint));
        when(userRepository.findByEmail("rahul@test.com")).thenReturn(Optional.of(rahul));

        assertEquals("Fan not working", complaintService.getById(10L, "rahul@test.com").title());
    }

    @Test
    void summaryShowsZeroForStatusesWithNoComplaints() {
        when(complaintRepository.countByStatus()).thenReturn(List.of(count(ComplaintStatus.OPEN, 3L)));

        Map<ComplaintStatus, Long> summary = complaintService.statusSummary();

        assertEquals(3L, summary.get(ComplaintStatus.OPEN));
        assertEquals(0L, summary.get(ComplaintStatus.IN_PROGRESS));
        assertEquals(0L, summary.get(ComplaintStatus.RESOLVED));
    }

    private static AppUser user(Long id, String name, String email, Role role) {
        AppUser u = new AppUser(name, email, "hash", role, "A-101");
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private static ComplaintRepository.StatusCount count(ComplaintStatus status, Long total) {
        return new ComplaintRepository.StatusCount() {
            public ComplaintStatus getStatus() { return status; }
            public Long getTotal() { return total; }
        };
    }
}
