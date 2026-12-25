package com.pavan.college.service;
import com.pavan.college.entity.*;
import com.pavan.college.exception.ResourceNotFoundException;
import com.pavan.college.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
/** CRUD for departments, courses, subjects, examinations, fees, timetable, announcements.
 *  Resolves form-submitted relation ids to managed entities before saving. */
@Service @Transactional
public class AcademicService {
    private final DepartmentRepository departments; private final CourseRepository courses;
    private final SubjectRepository subjects; private final ExaminationRepository examinations;
    private final FeeRepository fees; private final TimetableRepository timetable;
    private final AnnouncementRepository announcements; private final FacultyRepository faculty;
    public AcademicService(DepartmentRepository d, CourseRepository c, SubjectRepository s, ExaminationRepository e,
                           FeeRepository f, TimetableRepository t, AnnouncementRepository a, FacultyRepository fac) {
        departments=d; courses=c; subjects=s; examinations=e; fees=f; timetable=t; announcements=a; faculty=fac;
    }
    public List<Department> departments() { return departments.findAll(); }
    public Department department(Long id) { return departments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department not found: "+id)); }
    public Department saveDepartment(Department d) { return departments.save(d); }
    public void deleteDepartment(Long id) { departments.deleteById(id); }

    public List<Course> courses() { return courses.findAll(); }
    public Course course(Long id) { return courses.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found: "+id)); }
    public Course saveCourse(Course c) { c.setDepartment(department(c.getDepartment().getId())); return courses.save(c); }
    public void deleteCourse(Long id) { courses.deleteById(id); }

    public List<Subject> subjects() { return subjects.findAll(); }
    public Subject subject(Long id) { return subjects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Subject not found: "+id)); }
    public List<Subject> subjectsByFaculty(Long facultyId) { return subjects.findByFacultyId(facultyId); }
    public List<Subject> subjectsByCourse(Long courseId) { return subjects.findByCourseId(courseId); }
    public Subject saveSubject(Subject s) {
        s.setCourse(course(s.getCourse().getId()));
        s.setDepartment(s.getDepartment()!=null && s.getDepartment().getId()!=null ? department(s.getDepartment().getId()) : s.getCourse().getDepartment());
        s.setFaculty(s.getFaculty()!=null && s.getFaculty().getId()!=null
            ? faculty.findById(s.getFaculty().getId()).orElseThrow(() -> new ResourceNotFoundException("Faculty not found")) : null);
        return subjects.save(s);
    }
    public void deleteSubject(Long id) { subjects.deleteById(id); }

    public List<Examination> examinations() { return examinations.findAll(); }
    public Examination examination(Long id) { return examinations.findById(id).orElseThrow(() -> new ResourceNotFoundException("Examination not found: "+id)); }
    public Examination saveExamination(Examination e) { e.setCourse(course(e.getCourse().getId())); return examinations.save(e); }
    public void deleteExamination(Long id) { examinations.deleteById(id); }

    public List<Fee> fees() { return fees.findAll(); }
    public Fee fee(Long id) { return fees.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fee structure not found: "+id)); }
    public Fee saveFee(Fee f) { f.setCourse(course(f.getCourse().getId())); return fees.save(f); }
    public void deleteFee(Long id) { fees.deleteById(id); }

    public List<TimetableEntry> timetable() { return timetable.findAll(); }
    public TimetableEntry timetableEntry(Long id) { return timetable.findById(id).orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found: "+id)); }
    public List<TimetableEntry> timetableForCourse(Long courseId) { return timetable.findByCourseIdOrderByDayOfWeekAscStartTimeAsc(courseId); }
    public List<TimetableEntry> timetableForFaculty(Long facultyId) { return timetable.findByFacultyIdOrderByDayOfWeekAscStartTimeAsc(facultyId); }
    public TimetableEntry saveTimetable(TimetableEntry t) {
        t.setSubject(subject(t.getSubject().getId()));
        t.setCourse(course(t.getCourse().getId()));
        t.setFaculty(t.getFaculty()!=null && t.getFaculty().getId()!=null
            ? faculty.findById(t.getFaculty().getId()).orElseThrow(() -> new ResourceNotFoundException("Faculty not found")) : t.getSubject().getFaculty());
        return timetable.save(t);
    }
    public void deleteTimetable(Long id) { timetable.deleteById(id); }

    public List<Announcement> announcements() { return announcements.findByActiveTrueOrderByCreatedDateDesc(); }
    public List<Announcement> allAnnouncements() { return announcements.findAll(); }
    public Announcement announcement(Long id) { return announcements.findById(id).orElseThrow(() -> new ResourceNotFoundException("Announcement not found: "+id)); }
    public Announcement saveAnnouncement(Announcement a, String createdBy) {
        if (a.getId()==null) { a.setCreatedDate(LocalDate.now()); a.setCreatedBy(createdBy); }
        else { Announcement old = announcement(a.getId()); a.setCreatedDate(old.getCreatedDate()); a.setCreatedBy(old.getCreatedBy()); }
        if (a.getActive()==null) a.setActive(true);
        if (a.getTargetRole()==null || a.getTargetRole().isBlank()) a.setTargetRole("ALL");
        return announcements.save(a);
    }
    public void deleteAnnouncement(Long id) { announcements.deleteById(id); }
    public long departmentCount() { return departments.count(); }
    public long courseCount() { return courses.count(); }
    public long subjectCount() { return subjects.count(); }
}
