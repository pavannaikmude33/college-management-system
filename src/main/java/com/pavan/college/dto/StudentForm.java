package com.pavan.college.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class StudentForm {

    private Long id;
    @NotBlank
    private String username;

    private String password;
    @NotBlank
    private String rollNumber;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    @Email
    private String email;
    @Pattern(regexp="^[0-9+ -]{10,15}$",message="Enter a valid phone number")
    private String phone;

    private String address;

    private String gender;
    @Past
    private LocalDate dateOfBirth;

    private LocalDate admissionDate;
    @NotNull @Min(1) @Max(12)
    private Integer semester;

    private String status;
    @NotNull(message="Select a department")
    private Long departmentId;
    @NotNull(message="Select a course")
    private Long courseId;
    public Long getId(){return id;} public void setId(Long v){this.id=v;}
    public String getUsername(){return username;} public void setUsername(String v){this.username=v;}
    public String getPassword(){return password;} public void setPassword(String v){this.password=v;}
    public String getRollNumber(){return rollNumber;} public void setRollNumber(String v){this.rollNumber=v;}
    public String getFirstName(){return firstName;} public void setFirstName(String v){this.firstName=v;}
    public String getLastName(){return lastName;} public void setLastName(String v){this.lastName=v;}
    public String getEmail(){return email;} public void setEmail(String v){this.email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){this.phone=v;}
    public String getAddress(){return address;} public void setAddress(String v){this.address=v;}
    public String getGender(){return gender;} public void setGender(String v){this.gender=v;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){this.dateOfBirth=v;}
    public LocalDate getAdmissionDate(){return admissionDate;} public void setAdmissionDate(LocalDate v){this.admissionDate=v;}
    public Integer getSemester(){return semester;} public void setSemester(Integer v){this.semester=v;}
    public String getStatus(){return status;} public void setStatus(String v){this.status=v;}
    public Long getDepartmentId(){return departmentId;} public void setDepartmentId(Long v){this.departmentId=v;}
    public Long getCourseId(){return courseId;} public void setCourseId(Long v){this.courseId=v;}
}
