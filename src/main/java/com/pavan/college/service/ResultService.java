package com.pavan.college.service;
import com.pavan.college.entity.*;
import com.pavan.college.exception.ResourceNotFoundException;
import com.pavan.college.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class ResultService {
    private final ResultRepository results; private final StudentRepository students;
    private final ExaminationRepository examinations; private final SubjectRepository subjects;
    public ResultService(ResultRepository r, StudentRepository s, ExaminationRepository e, SubjectRepository sub) {
        results=r; students=s; examinations=e; subjects=sub;
    }
    public List<Result> findAll() { return results.findAll(); }
    public Result get(Long id) { return results.findById(id).orElseThrow(() -> new ResourceNotFoundException("Result not found: "+id)); }
    public List<Result> forStudent(Long studentId) { return results.findByStudentId(studentId); }
    public static String gradeFor(double marks, int maxMarks) {
        double pct = maxMarks>0 ? marks*100.0/maxMarks : marks;
        if (pct>=90) return "A+"; if (pct>=80) return "A"; if (pct>=70) return "B";
        if (pct>=60) return "C"; if (pct>=50) return "D"; if (pct>=40) return "E"; return "F";
    }
    public Result save(Result r) {
        r.setStudent(students.findById(r.getStudent().getId()).orElseThrow(() -> new ResourceNotFoundException("Student not found")));
        r.setExamination(examinations.findById(r.getExamination().getId()).orElseThrow(() -> new ResourceNotFoundException("Examination not found")));
        r.setSubject(subjects.findById(r.getSubject().getId()).orElseThrow(() -> new ResourceNotFoundException("Subject not found")));
        if (r.getMarksObtained() > r.getExamination().getMaxMarks())
            throw new IllegalArgumentException("Marks cannot exceed max marks ("+r.getExamination().getMaxMarks()+")");
        r.setGrade(gradeFor(r.getMarksObtained(), r.getExamination().getMaxMarks()));
        return results.save(r);
    }
    /** Faculty bulk marks entry; updates existing result for student+exam+subject. */
    public int saveBulk(Long examinationId, Long subjectId, List<Long> studentIds, List<Double> marks) {
        int saved=0;
        for (int i=0;i<studentIds.size();i++) {
            if (marks.get(i)==null) continue;
            Result r = results.findByStudentIdAndExaminationIdAndSubjectId(studentIds.get(i), examinationId, subjectId).orElseGet(Result::new);
            Student s=new Student(); s.setId(studentIds.get(i)); r.setStudent(s);
            Examination e=new Examination(); e.setId(examinationId); r.setExamination(e);
            Subject sub=new Subject(); sub.setId(subjectId); r.setSubject(sub);
            r.setMarksObtained(marks.get(i));
            save(r); saved++;
        }
        return saved;
    }
    public void delete(Long id) { results.deleteById(id); }
}
