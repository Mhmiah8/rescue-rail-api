package com.rescuerail.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateSubscriptionRequest(
        @NotBlank @Email String userEmail,
        @NotNull double lat,
        @NotNull double lng,
        @Min(0) double radiusKm,
        @Min(0) BigDecimal maxPrice,
        String query
) {
}
