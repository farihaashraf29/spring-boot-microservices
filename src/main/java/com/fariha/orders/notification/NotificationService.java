package com.fariha.orders.notification;

import com.fariha.orders.model.Order;

/**
 * A supporting service used BY the business layer.
 *
 * <p>Again an interface, for the same reason as the repository: the order
 * service only knows "notify someone". Whether that is email today, or SMS
 * or a message queue tomorrow, is not the order service's problem.
 */
public interface NotificationService {

    void notifyOrderCreated(Order order);
}
