package com.rescuerail.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MarkdownEventResponse(
        UUID eventId,
        UUID itemId,
        String itemTitle,
        BigDecimal oldPrice,
        BigDecimal newPrice,
        LocalDateTime timestamp
) {
}
