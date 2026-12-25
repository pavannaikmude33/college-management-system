package com.pavan.college.repository;
import com.pavan.college.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    java.util.Optional<Department> findByCode(String code);
}
