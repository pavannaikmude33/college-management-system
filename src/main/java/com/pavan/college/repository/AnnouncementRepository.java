package com.pavan.college.repository;
import com.pavan.college.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    java.util.List<Announcement> findByActiveTrueOrderByCreatedDateDesc();
}
