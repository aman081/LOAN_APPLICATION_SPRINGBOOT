package com.groww.loan_application.user.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateUserRequest(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotNull(message = "Monthly income is required")
        @Positive(message = "Monthly income must be positive")
        BigDecimal monthlyIncome,

        @NotNull(message = "Credit score is required")
        @Min(value = 300, message = "Credit score must be at least 300")
        @Max(value = 900, message = "Credit score must be at most 900")
        Integer creditScore
) {}