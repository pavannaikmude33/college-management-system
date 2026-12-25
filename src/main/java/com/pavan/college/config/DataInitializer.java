package com.pavan.college.config;
import com.pavan.college.entity.*;
import com.pavan.college.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
/**
 * Idempotent seed: demo login accounts + minimal reference data so the system
 * can be demoed immediately. Existing rows (by username/code) are never overwritten.
 * CHANGE demo passwords before any real deployment (see README).
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users; private final DepartmentRepository departments;
    private final CourseRepository courses; private final SubjectRepository subjects;
    private final StudentRepository students; private final FacultyRepository faculty;
    private final EnrollmentRepository enrollments; private final FeeRepository fees;
    private final FeePaymentRepository payments; private final TimetableRepository timetable;
    private final AnnouncementRepository announcements; private final ExaminationRepository examinations;
    private final AttendanceRepository attendance; private final ResultRepository results;
    private final PasswordEncoder encoder;
    public DataInitializer(UserRepository u, DepartmentRepository d, CourseRepository c, SubjectRepository s,
        StudentRepository st, FacultyRepository f, EnrollmentRepository e, FeeRepository fe, FeePaymentRepository fp,
        TimetableRepository t, AnnouncementRepository a, ExaminationRepository ex, AttendanceRepository at,
        ResultRepository r, PasswordEncoder enc) {
        users=u; departments=d; courses=c; subjects=s; students=st; faculty=f; enrollments=e; fees=fe;
        payments=fp; timetable=t; announcements=a; examinations=ex; attendance=at; results=r; encoder=enc;
    }
    private User user(String username, String rawPassword, String name, String email, Role role) {
        return users.findByUsername(username).orElseGet(() -> {
            User u=new User(); u.setUsername(username); u.setPassword(encoder.encode(rawPassword));
            u.setFullName(name); u.setEmail(email); u.setRole(role); u.setEnabled(true);
            return users.save(u);
        });
    }
    private Department dept(String name, String code, String desc) {
        return departments.findByCode(code).orElseGet(() -> {
            Department d=new Department(); d.setName(name); d.setCode(code); d.setDescription(desc);
            return departments.save(d);
        });
    }
    private Course course(String name, String code, Department d) {
        return courses.findByCode(code).orElseGet(() -> {
            Course c=new Course(); c.setName(name); c.setCode(code); c.setDurationYears(4);
            c.setTotalSemesters(8); c.setDepartment(d); return courses.save(c);
        });
    }
    private Subject subject(String name, String code, Course c, Faculty f) {
        return subjects.findByCode(code).orElseGet(() -> {
            Subject s=new Subject(); s.setName(name); s.setCode(code); s.setCredits(4); s.setSemester(3);
            s.setCourse(c); s.setDepartment(c.getDepartment()); s.setFaculty(f); return subjects.save(s);
        });
    }
    @Override @Transactional public void run(String... args) {
        user("admin", "admin123", "College Admin", "admin@college.edu", Role.ADMIN);
        Department cse = dept("Computer Science & Engineering", "CSE", "Computer science department");
        Department ece = dept("Electronics & Communication", "ECE", "Electronics department");
        Course btechCse = course("B.Tech Computer Science", "BTECH-CSE", cse);
        course("B.Tech Electronics", "BTECH-ECE", ece);

        Faculty fac = faculty.findByUserUsername("faculty1").orElseGet(() -> {
            Faculty f=new Faculty(); f.setEmployeeId("FAC001"); f.setFirstName("Anitha"); f.setLastName("Rao");
            f.setEmail("anitha.rao@college.edu"); f.setPhone("9876543210"); f.setDesignation("Assistant Professor");
            f.setQualification("M.Tech"); f.setJoiningDate(LocalDate.of(2020,7,1)); f.setDepartment(cse);
            f.setUser(user("faculty1","faculty123","Anitha Rao","anitha.rao@college.edu",Role.FACULTY));
            return faculty.save(f);
        });
        Subject javaSubject = subject("Java Programming", "CS301", btechCse, fac);
        Subject dbms = subject("Database Management Systems", "CS302", btechCse, fac);
        Subject os = subject("Operating Systems", "CS303", btechCse, fac);

        Student stu = students.findByUserUsername("student1").orElseGet(() -> {
            Student s=new Student(); s.setRollNumber("21CSE001"); s.setFirstName("Pavan"); s.setLastName("Naik");
            s.setEmail("student1@college.edu"); s.setPhone("9876543211"); s.setAddress("Hyderabad, Telangana");
            s.setGender("Male"); s.setDateOfBirth(LocalDate.of(2003,5,10)); s.setAdmissionDate(LocalDate.of(2021,8,1));
            s.setSemester(3); s.setStatus("ACTIVE"); s.setDepartment(cse); s.setCourse(btechCse);
            s.setUser(user("student1","student123","Pavan Naik","student1@college.edu",Role.STUDENT));
            return students.save(s);
        });
        students.findByUserUsername("student2").orElseGet(() -> {
            Student s=new Student(); s.setRollNumber("21CSE002"); s.setFirstName("Sneha"); s.setLastName("Reddy");
            s.setEmail("student2@college.edu"); s.setPhone("9876543212"); s.setAddress("Vijayawada, AP");
            s.setGender("Female"); s.setDateOfBirth(LocalDate.of(2003,9,15)); s.setAdmissionDate(LocalDate.of(2021,8,1));
            s.setSemester(3); s.setStatus("ACTIVE"); s.setDepartment(cse); s.setCourse(btechCse);
            s.setUser(user("student2","student123","Sneha Reddy","student2@college.edu",Role.STUDENT));
            return students.save(s);
        });
        for (Student s : students.findAll()) {
            for (Subject sub : java.util.List.of(javaSubject, dbms, os)) {
                if (!enrollments.existsByStudentIdAndSubjectId(s.getId(), sub.getId())) {
                    Enrollment e=new Enrollment(); e.setStudent(s); e.setSubject(sub);
                    e.setEnrolledDate(LocalDate.now()); e.setStatus("ENROLLED"); enrollments.save(e);
                }
            }
        }
        Fee fee = fees.findByCourseIdAndSemester(btechCse.getId(), 3).stream().findFirst().orElseGet(() -> {
            Fee f=new Fee(); f.setCourse(btechCse); f.setSemester(3); f.setAmount(new BigDecimal("45000"));
            f.setDueDate(LocalDate.now().plusDays(30)); f.setDescription("Semester 3 tuition fee"); return fees.save(f);
        });
        if (payments.findByStudentId(stu.getId()).isEmpty()) {
            FeePayment p=new FeePayment(); p.setStudent(stu); p.setFee(fee); p.setAmountPaid(new BigDecimal("30000"));
            p.setPaymentDate(LocalDate.now().minusDays(5)); p.setPaymentMode("UPI"); p.setTransactionRef("DEMO-TXN-001");
            p.setStatus("PAID"); payments.save(p);
        }
        if (timetable.findAll().isEmpty()) {
            Object[][] rows = {
                {"MONDAY", javaSubject, "09:00","10:00","Room 101"}, {"MONDAY", dbms, "10:00","11:00","Room 102"},
                {"TUESDAY", os, "09:00","10:00","Room 103"}, {"WEDNESDAY", javaSubject, "11:00","12:00","Lab 1"},
                {"THURSDAY", dbms, "09:00","10:00","Room 102"}, {"FRIDAY", os, "10:00","11:00","Room 103"}};
            for (Object[] r : rows) {
                TimetableEntry t=new TimetableEntry(); t.setDayOfWeek((String)r[0]); t.setSubject((Subject)r[1]);
                t.setFaculty(fac); t.setCourse(btechCse); t.setStartTime(LocalTime.parse((String)r[2]));
                t.setEndTime(LocalTime.parse((String)r[3])); t.setRoom((String)r[4]); timetable.save(t);
            }
        }
        Examination exam = examinations.findByCourseId(btechCse.getId()).stream().findFirst().orElseGet(() -> {
            Examination e=new Examination(); e.setName("Mid Semester Examination"); e.setExamType("MID_SEM");
            e.setSemester(3); e.setCourse(btechCse); e.setStartDate(LocalDate.now().plusDays(14));
            e.setEndDate(LocalDate.now().plusDays(20)); e.setMaxMarks(100); return examinations.save(e);
        });
        if (attendance.findByStudentId(stu.getId()).isEmpty()) {
            AttendanceStatus[] pattern = {AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.ABSENT,
                                          AttendanceStatus.PRESENT, AttendanceStatus.LATE};
            for (int i=0;i<pattern.length;i++) {
                Attendance a=new Attendance(); a.setStudent(stu); a.setSubject(javaSubject);
                a.setAttendanceDate(LocalDate.now().minusDays(i+1)); a.setStatus(pattern[i]); a.setMarkedBy(fac);
                attendance.save(a);
            }
        }
        if (results.findByStudentId(stu.getId()).isEmpty()) {
            Result r=new Result(); r.setStudent(stu); r.setExamination(exam); r.setSubject(javaSubject);
            r.setMarksObtained(86.0); r.setGrade("A"); results.save(r);
        }
        if (announcements.findAll().isEmpty()) {
            Announcement a=new Announcement(); a.setTitle("Welcome to the College Management System");
            a.setContent("Admissions, attendance, examinations, fees and timetables are now managed in one place.");
            a.setTargetRole("ALL"); a.setCreatedBy("admin"); a.setCreatedDate(LocalDate.now()); a.setActive(true);
            announcements.save(a);
            Announcement b=new Announcement(); b.setTitle("Mid Semester Examination Schedule");
            b.setContent("Mid semester examinations start in two weeks. Check your timetable and prepare well.");
            b.setTargetRole("ALL"); b.setCreatedBy("admin"); b.setCreatedDate(LocalDate.now()); b.setActive(true);
            announcements.save(b);
        }
    }
}
