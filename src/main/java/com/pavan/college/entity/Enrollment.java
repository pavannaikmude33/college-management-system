package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="enrollments", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","subject_id"}))
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    private LocalDate enrolledDate;
    @Column(length=20)
    private String status;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="subject_id", nullable=false)
    private Subject subject;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getEnrolledDate() { return enrolledDate; }
    public void setEnrolledDate(LocalDate enrolledDate) { this.enrolledDate = enrolledDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
}
