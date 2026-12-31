package com.fariha.orders.service;

import com.fariha.orders.exception.OrderNotFoundException;
import com.fariha.orders.model.Order;
import com.fariha.orders.model.OrderRequest;
import com.fariha.orders.model.OrderResponse;
import com.fariha.orders.notification.NotificationService;
import com.fariha.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST for the business layer — JUnit 5 + Mockito, no Spring, no HTTP,
 * no database.
 *
 * <p>This test is itself the proof that constructor injection works:
 * {@code @InjectMocks} builds OrderServiceImpl by passing the two
 * {@code @Mock} objects into its CONSTRUCTOR — exactly the same constructor
 * Spring uses in production. If the service created its own dependencies
 * with {@code new}, we could not substitute mocks and this test would be
 * impossible.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void createOrder_savesOrder_andNotifiesCustomer() {
        // Arrange: tell the mock repository what to return when save() is called
        OrderRequest request = new OrderRequest("Asha Khan", "Keyboard", 2, new BigDecimal("49.99"));
        Order saved = new Order(1L, "Asha Khan", "Keyboard", 2, new BigDecimal("49.99"), "CREATED");
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        // Act
        OrderResponse response = orderService.createOrder(request);

        // Assert: the response is built from the saved order, total included
        assertEquals(1L, response.id());
        assertEquals("Asha Khan", response.customerName());
        assertEquals(new BigDecimal("99.98"), response.total());
        assertEquals("CREATED", response.status());

        // And the notification collaborator really was called once
        verify(notificationService).notifyOrderCreated(saved);
    }

    @Test
    void getOrder_whenMissing_throwsOrderNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrder(99L));
    }
}
