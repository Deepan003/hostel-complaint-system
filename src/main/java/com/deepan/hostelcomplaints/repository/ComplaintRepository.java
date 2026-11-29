package com.deepan.hostelcomplaints.repository;

import com.deepan.hostelcomplaints.model.AppUser;
import com.deepan.hostelcomplaints.model.Complaint;
import com.deepan.hostelcomplaints.model.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    // SELECT * FROM complaints WHERE raised_by_id = ? ORDER BY created_at DESC
    List<Complaint> findByRaisedByOrderByCreatedAtDesc(AppUser raisedBy);

    // Oldest first, so the warden handles complaints in the order they came in
    List<Complaint> findByStatusOrderByCreatedAtAsc(ComplaintStatus status);

    List<Complaint> findAllByOrderByCreatedAtAsc();

    /**
     * A hand-written JPQL query (JPQL uses class names, not table names).
     * In plain SQL this is:
     *   SELECT status, COUNT(*) FROM complaints GROUP BY status
     */
    @Query("select c.status as status, count(c) as total from Complaint c group by c.status")
    List<StatusCount> countByStatus();

    /** Spring fills this interface from the query's "status" and "total" columns. */
    interface StatusCount {
        ComplaintStatus getStatus();
        Long getTotal();
    }
}
