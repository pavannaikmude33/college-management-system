package com.pavan.college.repository;
import com.pavan.college.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    java.util.Optional<Faculty> findByUserUsername(String username);
    java.util.List<Faculty> findByDepartmentId(Long departmentId);
}
