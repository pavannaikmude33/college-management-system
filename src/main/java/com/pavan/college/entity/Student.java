package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="students")
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable=false, unique=true, length=30)
    private String rollNumber;
    @NotBlank @Column(nullable=false)
    private String firstName;
    @NotBlank @Column(nullable=false)
    private String lastName;
    @Email @Column(unique=true)
    private String email;
    @Pattern(regexp="^[0-9+ -]{10,15}$", message="Enter a valid phone number")
    private String phone;
    @Column(length=500)
    private String address;
    @Column(length=20)
    private String gender;
    @Past
    private LocalDate dateOfBirth;

    private LocalDate admissionDate;
    @NotNull @Min(1) @Max(12)
    private Integer semester;
    @Column(length=20)
    private String status;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id", unique=true)
    private User user;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="department_id", nullable=false)
    private Department department;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="course_id", nullable=false)
    private Course course;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDate admissionDate) { this.admissionDate = admissionDate; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public String getFullName() { return firstName + " " + lastName; }
}
