package com.pavan.college.service;
import com.pavan.college.entity.*;
import com.pavan.college.exception.ResourceNotFoundException;
import com.pavan.college.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service @Transactional
public class AttendanceService {
    private final AttendanceRepository attendance; private final StudentRepository students;
    private final SubjectRepository subjects; private final EnrollmentRepository enrollments;
    public AttendanceService(AttendanceRepository a, StudentRepository s, SubjectRepository sub, EnrollmentRepository e) {
        attendance=a; students=s; subjects=sub; enrollments=e;
    }
    public List<Attendance> findAll() { return attendance.findAll(); }
    public Attendance get(Long id) { return attendance.findById(id).orElseThrow(() -> new ResourceNotFoundException("Attendance record not found: "+id)); }
    public List<Attendance> forStudent(Long studentId) { return attendance.findByStudentId(studentId); }
    /** Percentage where PRESENT and LATE count as attended. 0 when no records. */
    public double percentage(Long studentId) {
        long total = attendance.countByStudentId(studentId);
        if (total==0) return 0.0;
        long attended = attendance.countByStudentIdAndStatusIn(studentId, List.of(AttendanceStatus.PRESENT, AttendanceStatus.LATE));
        return Math.round(attended * 10000.0 / total) / 100.0;
    }
    public Map<String, Double> subjectWisePercentage(Long studentId) {
        Map<String, long[]> agg = new LinkedHashMap<>();
        for (Attendance a : attendance.findByStudentId(studentId)) {
            long[] v = agg.computeIfAbsent(a.getSubject().getName(), k -> new long[2]);
            v[1]++; if (a.getStatus()!=AttendanceStatus.ABSENT) v[0]++;
        }
        Map<String, Double> out = new LinkedHashMap<>();
        agg.forEach((k,v) -> out.put(k, v[1]==0 ? 0.0 : Math.round(v[0]*10000.0/v[1])/100.0));
        return out;
    }
    /** Bulk mark / update attendance for one subject on one date (idempotent per student). */
    public int markBulk(Long subjectId, LocalDate date, List<Long> studentIds, List<AttendanceStatus> statuses, Faculty markedBy) {
        Subject subject = subjects.findById(subjectId).orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        int saved = 0;
        for (int i=0;i<studentIds.size();i++) {
            Long sid = studentIds.get(i);
            Attendance a = attendance.findByStudentIdAndSubjectIdAndAttendanceDate(sid, subjectId, date).orElseGet(Attendance::new);
            a.setStudent(students.findById(sid).orElseThrow(() -> new ResourceNotFoundException("Student not found: "+sid)));
            a.setSubject(subject); a.setAttendanceDate(date); a.setStatus(statuses.get(i)); a.setMarkedBy(markedBy);
            attendance.save(a); saved++;
        }
        return saved;
    }
    public Attendance save(Attendance a) {
        a.setStudent(students.findById(a.getStudent().getId()).orElseThrow(() -> new ResourceNotFoundException("Student not found")));
        a.setSubject(subjects.findById(a.getSubject().getId()).orElseThrow(() -> new ResourceNotFoundException("Subject not found")));
        return attendance.save(a);
    }
    public void updateStatus(Long id, AttendanceStatus status) { Attendance a=get(id); a.setStatus(status); attendance.save(a); }
    public void delete(Long id) { attendance.deleteById(id); }
    public List<Student> studentsForSubject(Long subjectId) {
        return enrollments.findBySubjectId(subjectId).stream().map(Enrollment::getStudent).toList();
    }
}
