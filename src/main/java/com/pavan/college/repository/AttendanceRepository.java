package com.pavan.college.repository;
import com.pavan.college.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    java.util.List<Attendance> findByStudentId(Long studentId);
    java.util.List<Attendance> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    java.util.List<Attendance> findBySubjectIdAndAttendanceDate(Long subjectId, java.time.LocalDate date);
    java.util.Optional<Attendance> findByStudentIdAndSubjectIdAndAttendanceDate(Long studentId, Long subjectId, java.time.LocalDate date);
    long countByStudentIdAndStatusIn(Long studentId, java.util.Collection<com.pavan.college.entity.AttendanceStatus> statuses);
    long countByStudentId(Long studentId);
}
