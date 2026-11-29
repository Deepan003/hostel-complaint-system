package com.deepan.hostelcomplaints.service;

import com.deepan.hostelcomplaints.dto.ComplaintResponse;
import com.deepan.hostelcomplaints.dto.CreateComplaintRequest;
import com.deepan.hostelcomplaints.dto.UpdateStatusRequest;
import com.deepan.hostelcomplaints.exception.BadRequestException;
import com.deepan.hostelcomplaints.exception.ForbiddenException;
import com.deepan.hostelcomplaints.exception.NotFoundException;
import com.deepan.hostelcomplaints.model.AppUser;
import com.deepan.hostelcomplaints.model.Complaint;
import com.deepan.hostelcomplaints.model.ComplaintStatus;
import com.deepan.hostelcomplaints.model.Role;
import com.deepan.hostelcomplaints.repository.ComplaintRepository;
import com.deepan.hostelcomplaints.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** All the rules about complaints live here. */
@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public ComplaintService(ComplaintRepository complaintRepository, UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    /** A student raises a new complaint. It always starts as OPEN. */
    @Transactional
    public ComplaintResponse create(String studentEmail, CreateComplaintRequest request) {
        AppUser student = findUser(studentEmail);
        Complaint complaint = new Complaint(
                request.title().trim(),
                request.description().trim(),
                request.category(),
                student
        );
        return ComplaintResponse.from(complaintRepository.save(complaint));
    }

    /** A student sees only their own complaints, newest first. */
    @Transactional(readOnly = true)
    public List<ComplaintResponse> myComplaints(String studentEmail) {
        AppUser student = findUser(studentEmail);
        return complaintRepository.findByRaisedByOrderByCreatedAtDesc(student)
                .stream()
                .map(ComplaintResponse::from)
                .toList();
    }

    /** The warden sees every complaint, optionally only one status (e.g. only OPEN). */
    @Transactional(readOnly = true)
    public List<ComplaintResponse> allComplaints(ComplaintStatus status) {
        List<Complaint> complaints = (status == null)
                ? complaintRepository.findAllByOrderByCreatedAtAsc()
                : complaintRepository.findByStatusOrderByCreatedAtAsc(status);
        return complaints.stream().map(ComplaintResponse::from).toList();
    }

    /** Anyone logged in can open a complaint, but students only their own. */
    @Transactional(readOnly = true)
    public ComplaintResponse getById(Long id, String requesterEmail) {
        Complaint complaint = findComplaint(id);
        AppUser requester = findUser(requesterEmail);
        boolean isOwner = complaint.getRaisedBy().getId().equals(requester.getId());
        if (requester.getRole() != Role.WARDEN && !isOwner) {
            throw new ForbiddenException("You can only view your own complaints");
        }
        return ComplaintResponse.from(complaint);
    }

    /** The warden moves a complaint forward: OPEN -> IN_PROGRESS -> RESOLVED. */
    @Transactional
    public ComplaintResponse updateStatus(Long id, UpdateStatusRequest request) {
        Complaint complaint = findComplaint(id);
        try {
            complaint.changeStatus(request.status(), request.note());
        } catch (IllegalStateException e) {
            throw new BadRequestException(e.getMessage());
        }
        // No save() needed: inside a transaction, JPA notices the change and writes it automatically
        return ComplaintResponse.from(complaint);
    }

    /** How many complaints are in each status, e.g. {OPEN=4, IN_PROGRESS=2, RESOLVED=10}. */
    @Transactional(readOnly = true)
    public Map<ComplaintStatus, Long> statusSummary() {
        Map<ComplaintStatus, Long> summary = new EnumMap<>(ComplaintStatus.class);
        for (ComplaintStatus s : ComplaintStatus.values()) {
            summary.put(s, 0L); // show 0 for statuses with no complaints
        }
        for (ComplaintRepository.StatusCount row : complaintRepository.countByStatus()) {
            summary.put(row.getStatus(), row.getTotal());
        }
        return summary;
    }

    private AppUser findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }

    private Complaint findComplaint(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Complaint " + id + " not found"));
    }
}
