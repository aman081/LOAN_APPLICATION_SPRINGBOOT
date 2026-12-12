package com.groww.user_service.dto;

import java.math.BigDecimal;

public record UserResponse(
        Long id,
        String name,
        String email,
        BigDecimal monthlyIncome,
        Integer creditScore
) {}