package com.fariha.orders.model;

import java.math.BigDecimal;

/**
 * Domain model — one order.
 *
 * <p>This is a plain Java object (POJO). It has no Spring annotation and no
 * web or database code in it, so any layer can use it and it is easy to test.
 * In a JPA version of this service this class would carry {@code @Entity};
 * here the repository is in-memory so the model stays persistence-free.
 */
public class Order {

    private Long id;
    private String customerName;
    private String product;
    private int quantity;
    private BigDecimal unitPrice;
    private String status;

    public Order() {
    }

    public Order(Long id, String customerName, String product, int quantity,
                 BigDecimal unitPrice, String status) {
        this.id = id;
        this.customerName = customerName;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = status;
    }

    /** Total for this order line: quantity x unit price. Business rule lives on the model. */
    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
