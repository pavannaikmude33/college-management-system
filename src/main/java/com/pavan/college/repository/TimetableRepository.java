package com.pavan.college.repository;
import com.pavan.college.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {
    java.util.List<TimetableEntry> findByCourseIdOrderByDayOfWeekAscStartTimeAsc(Long courseId);
    java.util.List<TimetableEntry> findByFacultyIdOrderByDayOfWeekAscStartTimeAsc(Long facultyId);
}
