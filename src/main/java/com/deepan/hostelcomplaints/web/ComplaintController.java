package com.deepan.hostelcomplaints.web;

import com.deepan.hostelcomplaints.dto.ComplaintResponse;
import com.deepan.hostelcomplaints.dto.CreateComplaintRequest;
import com.deepan.hostelcomplaints.dto.UpdateStatusRequest;
import com.deepan.hostelcomplaints.model.ComplaintStatus;
import com.deepan.hostelcomplaints.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * The HTTP layer: turns requests into service calls and results into JSON.
 * Which role may call what is decided in SecurityConfig.
 * "Authentication auth" is the logged-in user; auth.getName() is their email.
 */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    /** Student: raise a complaint. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintResponse create(@Valid @RequestBody CreateComplaintRequest request, Authentication auth) {
        return complaintService.create(auth.getName(), request);
    }

    /** Student: list my complaints. */
    @GetMapping("/my")
    public List<ComplaintResponse> myComplaints(Authentication auth) {
        return complaintService.myComplaints(auth.getName());
    }

    /** Warden: list all complaints, e.g. /api/complaints?status=OPEN */
    @GetMapping
    public List<ComplaintResponse> all(@RequestParam(required = false) ComplaintStatus status) {
        return complaintService.allComplaints(status);
    }

    /** Warden: counts per status for a quick dashboard. */
    @GetMapping("/stats")
    public Map<ComplaintStatus, Long> stats() {
        return complaintService.statusSummary();
    }

    /** Student (own complaint) or warden: view one complaint. */
    @GetMapping("/{id}")
    public ComplaintResponse getOne(@PathVariable Long id, Authentication auth) {
        return complaintService.getById(id, auth.getName());
    }

    /** Warden: move a complaint forward and optionally leave a note. */
    @PatchMapping("/{id}/status")
    public ComplaintResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        return complaintService.updateStatus(id, request);
    }
}
