package com.groww.loan_application.loan.dto;

import java.math.BigDecimal;

public record UserDto(
        Long id,
        String name,
        String email,
        Integer creditScore,
        BigDecimal monthlyIncome
) {}