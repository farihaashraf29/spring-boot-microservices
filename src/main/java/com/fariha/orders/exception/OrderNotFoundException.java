package com.fariha.orders.exception;

/**
 * A business exception: the caller asked for an order that does not exist.
 *
 * <p>The service layer throws it; it does not know about HTTP status codes.
 * {@link GlobalExceptionHandler} is the one place that translates it into a
 * 404 response. That separation is why the same service could be reused by a
 * non-web caller unchanged.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Order not found: id=" + id);
    }
}
