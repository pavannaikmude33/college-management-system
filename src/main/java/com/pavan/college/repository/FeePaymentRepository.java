package com.pavan.college.repository;
import com.pavan.college.entity.FeePayment;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {
    java.util.List<FeePayment> findByStudentId(Long studentId);
}
