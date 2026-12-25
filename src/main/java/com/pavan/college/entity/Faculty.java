package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="faculty")
public class Faculty {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable=false, unique=true, length=30)
    private String employeeId;
    @NotBlank @Column(nullable=false)
    private String firstName;
    @NotBlank @Column(nullable=false)
    private String lastName;
    @Email @Column(unique=true)
    private String email;
    @Pattern(regexp="^[0-9+ -]{10,15}$", message="Enter a valid phone number")
    private String phone;

    private String designation;

    private String qualification;

    private LocalDate joiningDate;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id", unique=true)
    private User user;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="department_id", nullable=false)
    private Department department;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public String getFullName() { return firstName + " " + lastName; }
}
