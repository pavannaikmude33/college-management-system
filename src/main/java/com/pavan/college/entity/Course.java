package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="courses")
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable=false)
    private String name;
    @NotBlank @Column(nullable=false, unique=true, length=20)
    private String code;
    @NotNull @Min(1) @Max(6)
    private Integer durationYears;
    @NotNull @Min(1) @Max(12)
    private Integer totalSemesters;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="department_id", nullable=false)
    private Department department;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Integer getDurationYears() { return durationYears; }
    public void setDurationYears(Integer durationYears) { this.durationYears = durationYears; }
    public Integer getTotalSemesters() { return totalSemesters; }
    public void setTotalSemesters(Integer totalSemesters) { this.totalSemesters = totalSemesters; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
