package com.pavan.college.repository;
import com.pavan.college.entity.Fee;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FeeRepository extends JpaRepository<Fee, Long> {
    java.util.List<Fee> findByCourseId(Long courseId);
    java.util.List<Fee> findByCourseIdAndSemester(Long courseId, Integer semester);
}
