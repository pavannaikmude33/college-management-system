package com.pavan.college.repository;
import com.pavan.college.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<Student, Long> {
    java.util.Optional<Student> findByUserUsername(String username);
    java.util.List<Student> findByCourseId(Long courseId);
    java.util.List<Student> findByDepartmentId(Long departmentId);
    @org.springframework.data.jpa.repository.Query("select s from Student s where lower(s.firstName) like lower(concat('%',:q,'%')) or lower(s.lastName) like lower(concat('%',:q,'%')) or lower(s.rollNumber) like lower(concat('%',:q,'%')) or lower(s.email) like lower(concat('%',:q,'%'))")
    java.util.List<Student> search(@org.springframework.data.repository.query.Param("q") String q);
}
