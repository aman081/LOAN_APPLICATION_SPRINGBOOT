package com.groww.loan_application.loan.dto;

import com.groww.loan_application.loan.enums.LoanStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        Long userId,
        BigDecimal loanAmount,
        Integer tenureMonths,
        BigDecimal interestRate,
        BigDecimal emi,
        LoanStatus status,
        String rejectionReason,
        LocalDateTime createdAt
) {
}