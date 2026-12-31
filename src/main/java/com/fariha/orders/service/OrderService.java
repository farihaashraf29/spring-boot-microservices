package com.fariha.orders.service;

import com.fariha.orders.model.OrderRequest;
import com.fariha.orders.model.OrderResponse;

import java.util.List;

/**
 * BUSINESS / SERVICE LAYER — contract only.
 *
 * <p>The controller depends on this interface, not on the implementation.
 * The business rules live behind it, in {@code OrderServiceImpl}.
 */
public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    OrderResponse getOrder(Long id);

    List<OrderResponse> getAllOrders();

    void deleteOrder(Long id);
}
