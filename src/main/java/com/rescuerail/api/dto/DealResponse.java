package com.rescuerail.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DealResponse(
        UUID itemId,
        String title,
        String category,
        BigDecimal originalPrice,
        BigDecimal discountedPrice,
        String storeName,
        double lat,
        double lng
) {
}
