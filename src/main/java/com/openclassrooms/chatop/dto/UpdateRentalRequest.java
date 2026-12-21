package com.openclassrooms.chatop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateRentalRequest(
        @NotBlank String name,
        @NotNull @Positive BigDecimal surface,
        @NotNull @Positive BigDecimal price,
        @NotBlank String description
) {
}
