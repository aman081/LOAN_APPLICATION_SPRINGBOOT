package com.groww.loan_application.loan.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateLoanRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Loan amount is required")
        @DecimalMin(value = "1000.00", message = "Loan amount must be at least 1000")
        BigDecimal loanAmount,

        @NotNull(message = "Tenure is required")
        @Min(value = 6, message = "Tenure must be at least 6 months")
        @Max(value = 360, message = "Tenure cannot exceed 360 months")
        Integer tenureMonths
) {
}