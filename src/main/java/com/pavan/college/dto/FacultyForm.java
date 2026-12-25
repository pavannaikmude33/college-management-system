package com.pavan.college.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class FacultyForm {

    private Long id;
    @NotBlank
    private String username;

    private String password;
    @NotBlank
    private String employeeId;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    @Email
    private String email;
    @Pattern(regexp="^[0-9+ -]{10,15}$",message="Enter a valid phone number")
    private String phone;

    private String designation;

    private String qualification;

    private LocalDate joiningDate;
    @NotNull(message="Select a department")
    private Long departmentId;
    public Long getId(){return id;} public void setId(Long v){this.id=v;}
    public String getUsername(){return username;} public void setUsername(String v){this.username=v;}
    public String getPassword(){return password;} public void setPassword(String v){this.password=v;}
    public String getEmployeeId(){return employeeId;} public void setEmployeeId(String v){this.employeeId=v;}
    public String getFirstName(){return firstName;} public void setFirstName(String v){this.firstName=v;}
    public String getLastName(){return lastName;} public void setLastName(String v){this.lastName=v;}
    public String getEmail(){return email;} public void setEmail(String v){this.email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){this.phone=v;}
    public String getDesignation(){return designation;} public void setDesignation(String v){this.designation=v;}
    public String getQualification(){return qualification;} public void setQualification(String v){this.qualification=v;}
    public LocalDate getJoiningDate(){return joiningDate;} public void setJoiningDate(LocalDate v){this.joiningDate=v;}
    public Long getDepartmentId(){return departmentId;} public void setDepartmentId(Long v){this.departmentId=v;}
}
