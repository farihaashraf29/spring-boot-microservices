package com.fariha.orders.repository;

import com.fariha.orders.model.Order;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of {@link OrderRepository}.
 *
 * <p>{@code @Repository} tells Spring: create one bean of this class and
 * hand it to whoever asks for an OrderRepository through constructor
 * injection. {@code ConcurrentHashMap} + {@code AtomicLong} keep it safe
 * when several HTTP requests arrive at the same time.
 */
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final ConcurrentMap<Long, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(sequence.incrementAndGet());
        }
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
