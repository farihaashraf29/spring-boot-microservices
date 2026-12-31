package com.fariha.orders.repository;

import com.fariha.orders.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * DATA / REPOSITORY LAYER — contract only.
 *
 * <p>The service layer talks to this interface, never to a concrete class.
 * That is loose coupling: today the implementation is in-memory; tomorrow it
 * can be Spring Data JPA against a real database, and the service layer
 * does not change at all.
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findAll();

    void deleteById(Long id);
}
