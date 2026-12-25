package com.pavan.college.service;
import com.pavan.college.entity.*;
import com.pavan.college.exception.ResourceNotFoundException;
import com.pavan.college.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Service @Transactional
public class FeeService {
    private final FeeRepository fees; private final FeePaymentRepository payments; private final StudentRepository students;
    public FeeService(FeeRepository f, FeePaymentRepository p, StudentRepository s) { fees=f; payments=p; students=s; }
    public List<FeePayment> payments() { return payments.findAll(); }
    public List<FeePayment> paymentsForStudent(Long studentId) { return payments.findByStudentId(studentId); }
    public FeePayment getPayment(Long id) { return payments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Payment not found: "+id)); }
    public FeePayment recordPayment(FeePayment p) {
        p.setStudent(students.findById(p.getStudent().getId()).orElseThrow(() -> new ResourceNotFoundException("Student not found")));
        p.setFee(fees.findById(p.getFee().getId()).orElseThrow(() -> new ResourceNotFoundException("Fee structure not found")));
        if (p.getPaymentDate()==null) p.setPaymentDate(LocalDate.now());
        if (p.getStatus()==null || p.getStatus().isBlank()) p.setStatus("PAID");
        return payments.save(p);
    }
    public void deletePayment(Long id) { payments.deleteById(id); }
    /** Fee structures applicable to a student: their course, up to current semester. */
    public List<Fee> applicableFees(Student s) {
        return fees.findByCourseId(s.getCourse().getId()).stream()
            .filter(f -> f.getSemester() <= s.getSemester()).toList();
    }
    public BigDecimal totalFee(Student s) {
        return applicableFees(s).stream().map(Fee::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal totalPaid(Long studentId) {
        return payments.findByStudentId(studentId).stream().map(FeePayment::getAmountPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal pending(Student s) {
        BigDecimal p = totalFee(s).subtract(totalPaid(s.getId()));
        return p.signum() < 0 ? BigDecimal.ZERO : p;
    }
    public BigDecimal totalCollected() {
        return payments.findAll().stream().map(FeePayment::getAmountPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal totalPendingAll() {
        return students.findAll().stream().map(this::pending).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
