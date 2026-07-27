package com.jansamadhan.repository;

import com.jansamadhan.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByWardIdOrWardIsNull(Long wardId);
    List<Announcement> findAllByOrderByPublishedAtDesc();
}
