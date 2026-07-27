package com.jansamadhan.repository;

import com.jansamadhan.entity.Complaint;
import com.jansamadhan.enums.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, UUID>, JpaSpecificationExecutor<Complaint> {
    List<Complaint> findByCitizenId(UUID citizenId, Pageable pageable);
    
    Page<Complaint> findByCitizenIdAndIsDeletedFalse(UUID citizenId, Pageable pageable);
    
    Optional<Complaint> findByTrackingCode(String trackingCode);
    
    long countByStatus(ComplaintStatus status);
    
    long countByCitizenId(UUID citizenId);
    
    @Query("SELECT c.status, COUNT(c) FROM Complaint c WHERE c.isDeleted = false GROUP BY c.status")
    List<Object[]> countByStatusGrouped();
}
