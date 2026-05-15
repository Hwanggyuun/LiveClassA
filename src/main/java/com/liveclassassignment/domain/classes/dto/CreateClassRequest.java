package com.liveclassassignment.domain.classes.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateClassRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @Min(1) int capacity,
        @NotNull LocalDate enrollmentStartDate,
        @NotNull LocalDate enrollmentEndDate
) {
}
