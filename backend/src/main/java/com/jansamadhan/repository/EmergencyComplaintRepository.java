package com.jansamadhan.repository;

import com.jansamadhan.entity.EmergencyComplaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmergencyComplaintRepository extends JpaRepository<EmergencyComplaint, Long> {
    Optional<EmergencyComplaint> findByComplaintId(UUID complaintId);
}
