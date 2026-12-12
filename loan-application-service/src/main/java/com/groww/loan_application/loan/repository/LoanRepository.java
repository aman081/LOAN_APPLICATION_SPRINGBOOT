package com.groww.loan_application.loan.repository;

import com.groww.loan_application.loan.entity.LoanApplication;
import com.groww.loan_application.loan.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<LoanApplication, Long> {

    List<LoanApplication> findByUserId(Long userId);

    List<LoanApplication> findByStatus(LoanStatus status);
}