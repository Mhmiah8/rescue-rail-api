package com.rescuerail.api.service;

import com.rescuerail.api.dto.CreateSubscriptionRequest;
import com.rescuerail.api.dto.DealResponse;
import com.rescuerail.api.dto.MarkdownEventResponse;
import com.rescuerail.api.dto.OrderResponse;
import com.rescuerail.api.dto.ReserveItemRequest;
import com.rescuerail.api.exception.InsufficientStockException;
import com.rescuerail.api.exception.ResourceNotFoundException;
import com.rescuerail.api.model.InventoryItem;
import com.rescuerail.api.model.InventoryStatus;
import com.rescuerail.api.model.MarkdownEvent;
import com.rescuerail.api.model.RescueOrder;
import com.rescuerail.api.model.Store;
import com.rescuerail.api.model.Subscription;
import com.rescuerail.api.repository.InventoryItemRepository;
import com.rescuerail.api.repository.MarkdownEventRepository;
import com.rescuerail.api.repository.RescueOrderRepository;
import com.rescuerail.api.repository.StoreRepository;
import com.rescuerail.api.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RescueService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final InventoryItemRepository inventoryItemRepository;
    private final RescueOrderRepository rescueOrderRepository;
    private final StoreRepository storeRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final MarkdownEventRepository markdownEventRepository;

    @Transactional
    public OrderResponse reserveItem(ReserveItemRequest request) {
        InventoryItem item = inventoryItemRepository.findById(request.inventoryItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory item not found: " + request.inventoryItemId()));

        if (item.getStatus() != InventoryStatus.AVAILABLE
                || item.getQuantity() < request.quantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for inventory item: " + request.inventoryItemId());
        }

        item.setQuantity(item.getQuantity() - request.quantity());
        if (item.getQuantity() == 0) {
            item.setStatus(InventoryStatus.RESERVED);
        }
        InventoryItem savedItem = inventoryItemRepository.save(item);

        RescueOrder order = RescueOrder.builder()
                .inventoryItem(savedItem)
                .quantity(request.quantity())
                .totalPrice(savedItem.getDiscountedPrice()
                        .multiply(BigDecimal.valueOf(request.quantity())))
                .customerEmail(request.customerEmail())
                .createdAt(LocalDateTime.now())
                .build();
        RescueOrder savedOrder = rescueOrderRepository.save(order);

        return new OrderResponse(
                savedOrder.getId(),
                savedItem.getId(),
                savedOrder.getQuantity(),
                savedOrder.getTotalPrice(),
                savedOrder.getCustomerEmail(),
                savedOrder.getCreatedAt());
    }

    @Transactional
    public Subscription createSubscription(CreateSubscriptionRequest request) {
        Subscription subscription = Subscription.builder()
                .userEmail(request.userEmail())
                .lat(request.lat())
                .lng(request.lng())
                .radiusKm(request.radiusKm())
                .maxPrice(request.maxPrice())
                .query(request.query())
                .createdAt(LocalDateTime.now())
                .build();

        return subscriptionRepository.save(subscription);
    }

    public List<DealResponse> findNearbyDeals(
            double lat, double lng, double radiusKm, BigDecimal maxPrice) {
        return inventoryItemRepository.findByStatus(InventoryStatus.AVAILABLE).stream()
                .filter(item -> isWithinRadius(item.getStore(), lat, lng, radiusKm))
                .filter(item -> maxPrice == null
                        || item.getDiscountedPrice().compareTo(maxPrice) <= 0)
                .map(this::toDealResponse)
                .toList();
    }

    public List<MarkdownEventResponse> getRecentMarkdownEvents(
            UUID storeId, LocalDateTime since) {
        return markdownEventRepository.findByStoreIdAndTimestampAfter(storeId, since).stream()
                .map(this::toMarkdownEventResponse)
                .toList();
    }

    private boolean isWithinRadius(Store store, double latitude, double longitude, double radiusKm) {
        double latitudeDifference = Math.toRadians(store.getLatitude() - latitude);
        double longitudeDifference = Math.toRadians(store.getLongitude() - longitude);
        double haversine = Math.pow(Math.sin(latitudeDifference / 2), 2)
                + Math.cos(Math.toRadians(latitude))
                * Math.cos(Math.toRadians(store.getLatitude()))
                * Math.pow(Math.sin(longitudeDifference / 2), 2);
        double distanceKm = 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(haversine));
        return distanceKm <= radiusKm;
    }

    private DealResponse toDealResponse(InventoryItem item) {
        Store store = item.getStore();
        return new DealResponse(
                item.getId(),
                item.getTitle(),
                item.getCategory(),
                item.getOriginalPrice(),
                item.getDiscountedPrice(),
                store.getName(),
                store.getLatitude(),
                store.getLongitude());
    }

    private MarkdownEventResponse toMarkdownEventResponse(MarkdownEvent event) {
        InventoryItem item = event.getInventoryItem();
        return new MarkdownEventResponse(
                event.getId(),
                item.getId(),
                item.getTitle(),
                event.getOldPrice(),
                event.getNewPrice(),
                event.getTimestamp());
    }
}
