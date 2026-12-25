package com.pavan.college.repository;
import com.pavan.college.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ResultRepository extends JpaRepository<Result, Long> {
    java.util.List<Result> findByStudentId(Long studentId);
    java.util.List<Result> findBySubjectId(Long subjectId);
    java.util.Optional<Result> findByStudentIdAndExaminationIdAndSubjectId(Long studentId, Long examinationId, Long subjectId);
}
