package com.jansamadhan.repository;

import com.jansamadhan.entity.ComplaintDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplaintDocumentRepository extends JpaRepository<ComplaintDocument, Long> {
    List<ComplaintDocument> findByComplaintId(UUID complaintId);
}
