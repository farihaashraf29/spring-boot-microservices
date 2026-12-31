package com.fariha.orders.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PARENT class for all services in this project.
 *
 * <p>Behaviour that every service needs — logging in a consistent format and
 * basic defensive validation — is written ONCE here. Child classes such as
 * {@code OrderServiceImpl} extend this class and INHERIT that behaviour:
 * they call {@code logAction(...)} and {@code requirePositive(...)} as if
 * the methods were their own, without re-writing them.
 *
 * <p>Key points for interviews:
 * <ul>
 *   <li>{@code abstract} — you never create a BaseService directly; you only
 *       create a child of it.</li>
 *   <li>{@code protected} — only this class and its children can use these
 *       helpers; outside code cannot.</li>
 *   <li>The logger is created with {@code getClass()}, so log lines show the
 *       CHILD class name (OrderServiceImpl), not the parent's name. That is
 *       polymorphism: the same inherited code behaves per child.</li>
 * </ul>
 */
public abstract class BaseService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    /** Shared logging format for every child service. */
    protected void logAction(String action, Object detail) {
        log.info("[{}] {} -> {}", getClass().getSimpleName(), action, detail);
    }

    /** Shared validation: a text value a child service depends on must not be blank. */
    protected String requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    /** Shared validation: a quantity / count must be positive. */
    protected int requirePositive(int value, String fieldName) {
        if (value < 1) {
            throw new IllegalArgumentException(fieldName + " must be at least 1");
        }
        return value;
    }
}
