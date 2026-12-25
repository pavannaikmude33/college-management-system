package com.pavan.college.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name="fee_payments")
public class FeePayment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotNull @DecimalMin("0.01") @Column(nullable=false, precision=12, scale=2)
    private BigDecimal amountPaid;
    @NotNull
    private LocalDate paymentDate;
    @Column(length=30)
    private String paymentMode;
    @Column(length=80)
    private String transactionRef;
    @Column(length=20)
    private String status;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="fee_id", nullable=false)
    private Fee fee;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Fee getFee() { return fee; }
    public void setFee(Fee fee) { this.fee = fee; }
}
