package com.groww.loan_application.loan.service;

import com.groww.loan_application.loan.enums.LoanStatus;
import com.groww.loan_application.user.entity.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Service
public class LoanApprovalService {

    // static values (concrete/ provides baselines for bsiness logic
    private static final int MIN_CREDIT_SCORE = 650;
    private static final int PRIME_CREDIT_SCORE = 750;
    private static final BigDecimal PRIME_RATE = new BigDecimal("10.00");
    private static final BigDecimal STANDARD_RATE = new BigDecimal("12.50");
    private static final BigDecimal MAX_FOIR = new BigDecimal("0.40");


    public record ApprovalResult(
            BigDecimal interestRate,
            BigDecimal emi,
            LoanStatus status,
            String rejectionReason
    ) {}

    public ApprovalResult evaluate(User user, BigDecimal loanAmount, Integer tenureMonths) {
        if (user.getCreditScore() < MIN_CREDIT_SCORE) {
            return new ApprovalResult(
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    LoanStatus.REJECTED,
                    "Credit score below minimum threshold of " + MIN_CREDIT_SCORE
            );
        }

        BigDecimal annualRate = user.getCreditScore() >= PRIME_CREDIT_SCORE
                ? PRIME_RATE
                : STANDARD_RATE;

        BigDecimal emi = calculateEmi(loanAmount, annualRate, tenureMonths);
        BigDecimal maxAllowedEmi = user.getMonthlyIncome().multiply(MAX_FOIR);

        if (emi.compareTo(maxAllowedEmi) > 0) {
            return new ApprovalResult(
                    annualRate,
                    emi,
                    LoanStatus.REJECTED,
                    "EMI exceeds 40% of monthly income"
            );
        }

        return new ApprovalResult(annualRate, emi, LoanStatus.APPROVED, null);
    }


    //mathematics for business logic (EMI CALCULATION)

    public BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRate, int tenureMonths) {
        // Monthly interest rate: r = annualRate / (12 * 100)
        BigDecimal monthlyRate = annualRate.divide(
                BigDecimal.valueOf(1200),
                10,
                RoundingMode.HALF_UP
        );

        // (1 + r)^n
        BigDecimal onePlusRPowerN = BigDecimal.ONE
                .add(monthlyRate)
                .pow(tenureMonths, MathContext.DECIMAL128);

        // EMI = [P * r * (1 + r)^n] / [(1 + r)^n - 1]
        BigDecimal numerator = principal
                .multiply(monthlyRate)
                .multiply(onePlusRPowerN);

        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
}