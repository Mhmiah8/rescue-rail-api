package com.rescuerail.api.controller;

import com.rescuerail.api.dto.CreateSubscriptionRequest;
import com.rescuerail.api.dto.DealResponse;
import com.rescuerail.api.dto.MarkdownEventResponse;
import com.rescuerail.api.dto.OrderResponse;
import com.rescuerail.api.dto.ReserveItemRequest;
import com.rescuerail.api.model.Subscription;
import com.rescuerail.api.service.RescueService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class RescueController {

    private final RescueService rescueService;

    @PostMapping("/rescue/reserve")
    public ResponseEntity<OrderResponse> reserveItem(
            @Valid @RequestBody ReserveItemRequest request) {
        return ResponseEntity.ok(rescueService.reserveItem(request));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<Subscription> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rescueService.createSubscription(request));
    }

    @GetMapping("/deals/nearby")
    public ResponseEntity<List<DealResponse>> findNearbyDeals(
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") double lat,
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") double lng,
            @RequestParam(defaultValue = "10.0") @Min(0) double radiusKm,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(rescueService.findNearbyDeals(lat, lng, radiusKm, maxPrice));
    }

    @GetMapping("/markdown-events")
    public ResponseEntity<List<MarkdownEventResponse>> getRecentMarkdownEvents(
            @RequestParam UUID storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime since) {
        return ResponseEntity.ok(rescueService.getRecentMarkdownEvents(storeId, since));
    }
}
