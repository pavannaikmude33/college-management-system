package com.pavan.college.repository;
import com.pavan.college.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepository extends JpaRepository<Course, Long> {
    java.util.Optional<Course> findByCode(String code);
    java.util.List<Course> findByDepartmentId(Long departmentId);
}
