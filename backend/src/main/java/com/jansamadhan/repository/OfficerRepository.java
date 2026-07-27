package com.jansamadhan.repository;

import com.jansamadhan.entity.Officer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OfficerRepository extends JpaRepository<Officer, Long> {
    Optional<Officer> findByUserId(UUID userId);
    List<Officer> findByDepartmentId(Long departmentId);
    List<Officer> findByWardId(Long wardId);
    Optional<Officer> findByUserEmail(String email);
}
