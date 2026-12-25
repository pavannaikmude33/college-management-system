package com.pavan.college.repository;
import com.pavan.college.entity.Examination;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ExaminationRepository extends JpaRepository<Examination, Long> {
    java.util.List<Examination> findByCourseId(Long courseId);
}
