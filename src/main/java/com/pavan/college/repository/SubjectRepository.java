package com.pavan.college.repository;
import com.pavan.college.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    java.util.Optional<Subject> findByCode(String code);
    java.util.List<Subject> findByFacultyId(Long facultyId);
    java.util.List<Subject> findByCourseId(Long courseId);
}
