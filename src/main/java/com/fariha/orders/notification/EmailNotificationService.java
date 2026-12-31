package com.fariha.orders.notification;

import com.fariha.orders.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Email implementation of {@link NotificationService}.
 *
 * <p>{@code @Service} registers it as a bean, so Spring can inject it into
 * {@code OrderServiceImpl}'s constructor. In production this class would use
 * JavaMailSender; here it logs the message it would send, which keeps the
 * example runnable with no mail server.
 */
@Service
public class EmailNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    @Override
    public void notifyOrderCreated(Order order) {
        // A real implementation would build and send an email here.
        log.info("EMAIL -> customer={} : your order #{} for '{}' is confirmed, total={}",
                order.getCustomerName(), order.getId(), order.getProduct(), order.total());
    }
}
