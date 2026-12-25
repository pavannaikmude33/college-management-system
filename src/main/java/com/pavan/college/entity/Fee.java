package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="fees", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","semester"}))
public class Fee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotNull @Min(1) @Max(12)
    private Integer semester;
    @NotNull @DecimalMin("0.0") @Column(nullable=false, precision=12, scale=2)
    private BigDecimal amount;

    private LocalDate dueDate;
    @Column(length=300)
    private String description;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="course_id", nullable=false)
    private Course course;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}
