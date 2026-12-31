package com.fariha.orders.service;

import com.fariha.orders.exception.OrderNotFoundException;
import com.fariha.orders.model.Order;
import com.fariha.orders.model.OrderRequest;
import com.fariha.orders.model.OrderResponse;
import com.fariha.orders.notification.NotificationService;
import com.fariha.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * BUSINESS / SERVICE LAYER — implementation. This is a CHILD class in two ways:
 *
 * <pre>
 *   BaseService  (parent: shared logging + validation)
 *       ^
 *       | extends
 *   OrderServiceImpl  ---- implements ----&gt;  OrderService (interface)
 * </pre>
 *
 * <p>CONSTRUCTOR DEPENDENCY INJECTION — the heart of this project:
 * this class never writes {@code new OrderRepository()} or
 * {@code new EmailNotificationService()}. It only declares what it NEEDS in
 * its constructor, as interfaces, and Spring supplies the real beans when it
 * creates this object. Because the fields are {@code final} and set once in
 * the constructor, the object is complete and safe from the moment it exists,
 * and in a unit test we can pass in Mockito mocks through the same constructor
 * with no Spring running at all.
 */
@Service
public class OrderServiceImpl extends BaseService implements OrderService {

    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    public OrderServiceImpl(OrderRepository orderRepository,
                            NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
    }

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        // Inherited from BaseService (parent) — child uses parent behaviour:
        requireNotBlank(request.getCustomerName(), "customerName");
        requirePositive(request.getQuantity(), "quantity");

        Order order = new Order(
                null,
                request.getCustomerName(),
                request.getProduct(),
                request.getQuantity(),
                request.getUnitPrice(),
                "CREATED"
        );

        Order saved = orderRepository.save(order);

        // Also inherited from BaseService:
        logAction("ORDER_CREATED", "id=" + saved.getId());

        notificationService.notifyOrderCreated(saved);
        return OrderResponse.from(saved);
    }

    @Override
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return OrderResponse.from(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Override
    public void deleteOrder(Long id) {
        // Reuse getOrder so a missing id fails the same way everywhere (404).
        getOrder(id);
        orderRepository.deleteById(id);
        logAction("ORDER_DELETED", "id=" + id);
    }
}
