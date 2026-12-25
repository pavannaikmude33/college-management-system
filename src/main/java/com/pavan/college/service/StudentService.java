package com.pavan.college.service;
import com.pavan.college.dto.StudentForm;
import com.pavan.college.entity.*;
import com.pavan.college.exception.ResourceNotFoundException;
import com.pavan.college.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
@Service @Transactional
public class StudentService {
    private final StudentRepository students; private final UserRepository users;
    private final DepartmentRepository departments; private final CourseRepository courses;
    private final EnrollmentRepository enrollments; private final SubjectRepository subjects;
    private final PasswordEncoder encoder;
    public StudentService(StudentRepository s, UserRepository u, DepartmentRepository d, CourseRepository c,
                          EnrollmentRepository e, SubjectRepository sub, PasswordEncoder enc) {
        students=s; users=u; departments=d; courses=c; enrollments=e; subjects=sub; encoder=enc;
    }
    public List<Student> findAll() { return students.findAll(); }
    public List<Student> search(String q) { return (q==null||q.isBlank()) ? findAll() : students.search(q.trim()); }
    public Student get(Long id) { return students.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student not found: "+id)); }
    public Student byUsername(String username) { return students.findByUserUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for "+username)); }
    public long count() { return students.count(); }
    public Student save(StudentForm f) {
        Student s = f.getId()!=null ? get(f.getId()) : new Student();
        User user = s.getUser();
        if (user == null) {
            if (users.existsByUsername(f.getUsername())) throw new IllegalArgumentException("Username already exists: "+f.getUsername());
            if (f.getPassword()==null || f.getPassword().length()<6) throw new IllegalArgumentException("Password must be at least 6 characters for a new student");
            user = new User(); user.setUsername(f.getUsername()); user.setPassword(encoder.encode(f.getPassword()));
            user.setRole(Role.STUDENT); user.setEnabled(true);
        } else {
            user.setUsername(f.getUsername());
            if (f.getPassword()!=null && !f.getPassword().isBlank()) {
                if (f.getPassword().length()<6) throw new IllegalArgumentException("Password must be at least 6 characters");
                user.setPassword(encoder.encode(f.getPassword()));
            }
        }
        user.setFullName(f.getFirstName()+" "+f.getLastName()); user.setEmail(f.getEmail());
        s.setUser(users.save(user));
        s.setRollNumber(f.getRollNumber()); s.setFirstName(f.getFirstName()); s.setLastName(f.getLastName());
        s.setEmail(f.getEmail()); s.setPhone(f.getPhone()); s.setAddress(f.getAddress()); s.setGender(f.getGender());
        s.setDateOfBirth(f.getDateOfBirth());
        s.setAdmissionDate(f.getAdmissionDate()!=null ? f.getAdmissionDate() : LocalDate.now());
        s.setSemester(f.getSemester()); s.setStatus(f.getStatus()!=null && !f.getStatus().isBlank() ? f.getStatus() : "ACTIVE");
        s.setDepartment(departments.findById(f.getDepartmentId()).orElseThrow(() -> new ResourceNotFoundException("Department not found")));
        s.setCourse(courses.findById(f.getCourseId()).orElseThrow(() -> new ResourceNotFoundException("Course not found")));
        boolean isNew = s.getId()==null;
        s = students.save(s);
        if (isNew) { // admission: auto-enroll in subjects of the course + semester
            for (Subject sub : subjects.findByCourseId(s.getCourse().getId())) {
                if (sub.getSemester().equals(s.getSemester()) && !enrollments.existsByStudentIdAndSubjectId(s.getId(), sub.getId())) {
                    Enrollment e = new Enrollment(); e.setStudent(s); e.setSubject(sub);
                    e.setEnrolledDate(LocalDate.now()); e.setStatus("ENROLLED"); enrollments.save(e);
                }
            }
        }
        return s;
    }
    public void delete(Long id) { Student s=get(id); User u=s.getUser(); students.delete(s); if(u!=null) users.delete(u); }
    public StudentForm toForm(Student s) {
        StudentForm f=new StudentForm(); f.setId(s.getId());
        if (s.getUser()!=null) f.setUsername(s.getUser().getUsername());
        f.setRollNumber(s.getRollNumber()); f.setFirstName(s.getFirstName()); f.setLastName(s.getLastName());
        f.setEmail(s.getEmail()); f.setPhone(s.getPhone()); f.setAddress(s.getAddress()); f.setGender(s.getGender());
        f.setDateOfBirth(s.getDateOfBirth()); f.setAdmissionDate(s.getAdmissionDate()); f.setSemester(s.getSemester());
        f.setStatus(s.getStatus()); f.setDepartmentId(s.getDepartment().getId()); f.setCourseId(s.getCourse().getId());
        return f;
    }
}
