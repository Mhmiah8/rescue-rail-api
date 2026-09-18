package com.rescuerail.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        UUID itemId,
        int quantity,
        BigDecimal totalPrice,
        String customerEmail,
        LocalDateTime createdAt
) {
}
