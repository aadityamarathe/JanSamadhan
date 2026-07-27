package com.jansamadhan.repository;

import com.jansamadhan.entity.ComplaintAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment, Long> {
    List<ComplaintAssignment> findByComplaintId(UUID complaintId);
    List<ComplaintAssignment> findByOfficerIdAndUnassignedAtIsNull(Long officerId);
    List<ComplaintAssignment> findByComplaintIdAndUnassignedAtIsNull(UUID complaintId);
}
