package com.rescuerail.api.service;

import com.rescuerail.api.dto.CreateSubscriptionRequest;
import com.rescuerail.api.dto.DealResponse;
import com.rescuerail.api.dto.OrderResponse;
import com.rescuerail.api.dto.ReserveItemRequest;
import com.rescuerail.api.exception.InsufficientStockException;
import com.rescuerail.api.exception.ResourceNotFoundException;
import com.rescuerail.api.model.InventoryItem;
import com.rescuerail.api.model.InventoryStatus;
import com.rescuerail.api.model.RescueOrder;
import com.rescuerail.api.model.Store;
import com.rescuerail.api.repository.InventoryItemRepository;
import com.rescuerail.api.repository.MarkdownEventRepository;
import com.rescuerail.api.repository.RescueOrderRepository;
import com.rescuerail.api.repository.StoreRepository;
import com.rescuerail.api.repository.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RescueServiceTest {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private RescueOrderRepository rescueOrderRepository;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private MarkdownEventRepository markdownEventRepository;

    @InjectMocks
    private RescueService rescueService;

    @Test
    void reserveItem_Success() {
        UUID itemId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        ReserveItemRequest request = new ReserveItemRequest(itemId, 3, "customer@example.com");
        InventoryItem item = InventoryItem.builder()
                .id(itemId)
                .discountedPrice(new BigDecimal("2.50"))
                .quantity(3)
                .status(InventoryStatus.AVAILABLE)
                .build();
        when(inventoryItemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(inventoryItemRepository.save(item)).thenReturn(item);
                doAnswer(invocation -> {
                        RescueOrder order = invocation.getArgument(0);
                        order.setId(orderId);
                        return order;
                }).when(rescueOrderRepository).save(any(RescueOrder.class));

        OrderResponse response = rescueService.reserveItem(request);

        assertThat(item.getQuantity()).isZero();
        assertThat(item.getStatus()).isEqualTo(InventoryStatus.RESERVED);
        assertThat(response.orderId()).isEqualTo(orderId);
        assertThat(response.itemId()).isEqualTo(itemId);
        assertThat(response.quantity()).isEqualTo(3);
        assertThat(response.totalPrice()).isEqualByComparingTo("7.50");
        assertThat(response.customerEmail()).isEqualTo("customer@example.com");
        verify(inventoryItemRepository).save(item);
        verify(rescueOrderRepository).save(any(RescueOrder.class));
    }

    @Test
    void reserveItem_InsufficientStock_ThrowsException() {
        UUID itemId = UUID.randomUUID();
        ReserveItemRequest request = new ReserveItemRequest(itemId, 4, "customer@example.com");
        InventoryItem item = InventoryItem.builder()
                .id(itemId)
                .quantity(2)
                .status(InventoryStatus.AVAILABLE)
                .build();
        when(inventoryItemRepository.findById(itemId)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> rescueService.reserveItem(request))
                .isInstanceOf(InsufficientStockException.class);

        verify(rescueOrderRepository, never()).save(any(RescueOrder.class));
        verify(inventoryItemRepository, never()).save(any(InventoryItem.class));
    }

    @Test
    void reserveItem_ItemNotFound_ThrowsException() {
        UUID itemId = UUID.randomUUID();
        ReserveItemRequest request = new ReserveItemRequest(itemId, 1, "customer@example.com");
        when(inventoryItemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rescueService.reserveItem(request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(rescueOrderRepository, never()).save(any(RescueOrder.class));
    }

    @Test
    void findNearbyDeals() {
        Store nearbyStore = Store.builder()
                .name("Nearby Market")
                .latitude(0.05)
                .longitude(0.0)
                .build();
        Store distantStore = Store.builder()
                .name("Distant Market")
                .latitude(1.0)
                .longitude(0.0)
                .build();
        InventoryItem nearbyItem = InventoryItem.builder()
                .id(UUID.randomUUID())
                .store(nearbyStore)
                .title("Fresh bread")
                .category("Bakery")
                .originalPrice(new BigDecimal("5.00"))
                .discountedPrice(new BigDecimal("2.00"))
                .status(InventoryStatus.AVAILABLE)
                .build();
        InventoryItem distantItem = InventoryItem.builder()
                .id(UUID.randomUUID())
                .store(distantStore)
                .title("Distant fruit")
                .discountedPrice(new BigDecimal("1.00"))
                .status(InventoryStatus.AVAILABLE)
                .build();
        InventoryItem overBudgetItem = InventoryItem.builder()
                .id(UUID.randomUUID())
                .store(nearbyStore)
                .title("Premium bread")
                .discountedPrice(new BigDecimal("20.00"))
                .status(InventoryStatus.AVAILABLE)
                .build();
        when(inventoryItemRepository.findByStatus(InventoryStatus.AVAILABLE))
                .thenReturn(List.of(nearbyItem, distantItem, overBudgetItem));

        List<DealResponse> results = rescueService.findNearbyDeals(
                0.0, 0.0, 10.0, new BigDecimal("10.00"));

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().itemId()).isEqualTo(nearbyItem.getId());
        assertThat(results.getFirst().storeName()).isEqualTo("Nearby Market");
    }
}
