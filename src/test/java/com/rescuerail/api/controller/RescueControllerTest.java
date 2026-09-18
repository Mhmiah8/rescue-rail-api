package com.rescuerail.api.controller;

import com.rescuerail.api.dto.OrderResponse;
import com.rescuerail.api.exception.GlobalExceptionHandler;
import com.rescuerail.api.model.Subscription;
import com.rescuerail.api.service.RescueService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RescueController.class)
@Import(GlobalExceptionHandler.class)
class RescueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RescueService rescueService;

    @Test
    void reserveItem_ReturnsOkWithResponse() throws Exception {
        UUID itemId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        OrderResponse response = new OrderResponse(
                orderId,
                itemId,
                2,
                new BigDecimal("5.00"),
                "customer@example.com",
                LocalDateTime.of(2026, 9, 17, 12, 0));
        when(rescueService.reserveItem(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/rescue/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inventoryItemId": "%s",
                                  "quantity": 2,
                                  "customerEmail": "customer@example.com"
                                }
                                """.formatted(itemId)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.orderId").value(orderId.toString()))
                .andExpect(jsonPath("$.itemId").value(itemId.toString()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.totalPrice").value(5.00))
                .andExpect(jsonPath("$.customerEmail").value("customer@example.com"));
    }

    @Test
    void reserveItem_InvalidPayload_ReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/rescue/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inventoryItemId": null,
                                  "quantity": 0,
                                  "customerEmail": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").exists())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Request validation failed."))
                .andExpect(jsonPath("$.errors.inventoryItemId").exists())
                .andExpect(jsonPath("$.errors.quantity").exists())
                .andExpect(jsonPath("$.errors.customerEmail").exists());
    }

    @Test
    void createSubscription_ReturnsCreated() throws Exception {
        UUID subscriptionId = UUID.randomUUID();
        Subscription subscription = Subscription.builder()
                .id(subscriptionId)
                .userEmail("customer@example.com")
                .lat(51.5)
                .lng(-0.1)
                .radiusKm(10.0)
                .maxPrice(new BigDecimal("15.00"))
                .query("bread")
                .createdAt(LocalDateTime.of(2026, 9, 17, 12, 0))
                .build();
        when(rescueService.createSubscription(any())).thenReturn(subscription);

        mockMvc.perform(post("/api/v1/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userEmail": "customer@example.com",
                                  "lat": 51.5,
                                  "lng": -0.1,
                                  "radiusKm": 10.0,
                                  "maxPrice": 15.00,
                                  "query": "bread"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(subscriptionId.toString()))
                .andExpect(jsonPath("$.userEmail").value("customer@example.com"));
    }
}
