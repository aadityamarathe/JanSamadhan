package com.jansamadhan.repository;

import com.jansamadhan.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {
    List<Ward> findByCityId(Long cityId);
    List<Ward> findByNameContainingIgnoreCase(String name);
}
