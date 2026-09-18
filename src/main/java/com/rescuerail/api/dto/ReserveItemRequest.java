package com.rescuerail.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReserveItemRequest(
        @NotNull UUID inventoryItemId,
        @Min(1) int quantity,
        @NotBlank @Email String customerEmail
) {
}
