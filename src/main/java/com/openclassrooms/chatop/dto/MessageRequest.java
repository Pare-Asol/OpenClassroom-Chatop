package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MessageRequest(
        @NotBlank String message,
        @NotNull @Positive @JsonProperty("rental_id") Integer rentalId,
        @NotNull @Positive @JsonProperty("user_id") Integer userId
) {
}
