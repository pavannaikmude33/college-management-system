package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="attendance", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","subject_id","attendance_date"}))
public class Attendance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotNull @Column(name="attendance_date", nullable=false)
    private LocalDate attendanceDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private AttendanceStatus status;
    @Column(length=300)
    private String remarks;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="subject_id", nullable=false)
    private Subject subject;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="marked_by_id")
    private Faculty markedBy;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Faculty getMarkedBy() { return markedBy; }
    public void setMarkedBy(Faculty markedBy) { this.markedBy = markedBy; }
}
