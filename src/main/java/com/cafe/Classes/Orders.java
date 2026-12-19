
package com.cafe.Classes;

import com.cafe.Users.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;

public class Orders {

    private Customer customer;
    private Cashier cashier;
    private int orderid;
    private OrderStatus status;
    private OrderMethod method;
    private String notes;
    private LocalDateTime createdAt;
    private List<OrderItems> items;
    private List<Payment> payments;


    // Constructor for creating new orders
    public Orders(Customer customer, Cashier cashier, OrderMethod method, String notes) {

        if (customer == null && method != OrderMethod.CASHIER) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        if (method == null) {
            throw new IllegalArgumentException("Order method cannot be null");
        }

        if (method == OrderMethod.CASHIER && cashier == null) {
            throw new IllegalArgumentException("Cashier cannot be null for cashier orders");
        }

        this.status = OrderStatus.PENDING;
        this.customer = customer;
        this.cashier = cashier;
        this.method = method;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.payments = new ArrayList<>();
    }


    // Constructor for Customer Orders
    public Orders(Customer customer, OrderMethod method, String notes) {
        this(customer, null, method, notes);
    }


    // Constructor for loading existing orders from Database
    // Allows null customer/cashier for old database records
    public Orders(int orderId, Customer customer, Cashier cashier,
                  OrderMethod method, String notes) {

        if (method == null) {
            throw new IllegalArgumentException("Order method cannot be null");
        }

        this.orderid = orderId;
        this.status = OrderStatus.PENDING;
        this.customer = customer;
        this.cashier = cashier;
        this.method = method;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.payments = new ArrayList<>();
    }


    // Setters used when loading orders from Database

    public void setStatusFromDatabase(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }

        this.status = status;
    }

    public void setOrderid(int orderid) {
        this.orderid = orderid;
    }

    public void setOrderDate(LocalDateTime createdAt) {
        if (createdAt == null) {
            throw new IllegalArgumentException("Order date cannot be null");
        }

        this.createdAt = createdAt;
    }


    // Getters

    public Customer getCustomer() {
        return customer;
    }

    public Cashier getCashier() {
        return cashier;
    }

    public int getOrderid() {
        return orderid;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public OrderMethod getMethod() {
        return method;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getOrderDate() {
        return createdAt;
    }

    public List<OrderItems> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(new ArrayList<>(payments));
    }


    // Order Methods

    public void addItem(Products product, int quantity) {

        if (!payments.isEmpty()) {
            throw new IllegalStateException("Cannot modify order after payment");
        }

        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled order.");
        }

        if (product == null) {
            throw new IllegalArgumentException("Product can't be null");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        for (OrderItems item : items) {

            if (item.getProduct().getProductId() == product.getProductId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        items.add(new OrderItems(product, quantity));
    }


    // Used when loading order items from Database
    public void addLoadedItem(OrderItems item) {

        if (item == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }

        items.add(item);
    }


    public void removeItem(int productId) {

        if (!payments.isEmpty()) {
            throw new IllegalStateException("Cannot modify order after payment");
        }

        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled order.");
        }

        for (int i = 0; i < items.size(); i++) {

            if (items.get(i).getProduct().getProductId() == productId) {
                items.remove(i);
                return;
            }
        }

        throw new IllegalArgumentException("Product not found in order");
    }


    public void updateQuantity(int productId, int newQuantity) {

        if (!payments.isEmpty()) {
            throw new IllegalStateException("Cannot modify order after payment");
        }

        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled order.");
        }

        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity can't be negative");
        }

        for (int i = 0; i < items.size(); i++) {

            if (items.get(i).getProduct().getProductId() == productId) {

                if (newQuantity == 0) {
                    items.remove(i);
                } else {
                    items.get(i).setQuantity(newQuantity);
                }

                return;
            }
        }

        throw new IllegalArgumentException("Product not found in order");
    }


    public BigDecimal calculateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItems item : items) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }


    // Order Status Methods

    public void updateStatus(OrderStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException("New status not found");
        }

        if (status == OrderStatus.PENDING
                && newStatus == OrderStatus.CONFIRMED
                && items.isEmpty()) {

            throw new IllegalStateException("Cannot confirm an empty order");
        }

        switch (status) {

            case PENDING:

                if (newStatus != OrderStatus.CONFIRMED
                        && newStatus != OrderStatus.CANCELLED) {

                    throw new IllegalStateException("You can't skip these status transitions.");
                }

                break;


            case CONFIRMED:

                if (newStatus != OrderStatus.PREPARING
                        && newStatus != OrderStatus.CANCELLED) {

                    throw new IllegalStateException("You can't skip these status transitions.");
                }

                break;


            case PREPARING:

                if (newStatus != OrderStatus.READY
                        && newStatus != OrderStatus.CANCELLED) {

                    throw new IllegalStateException("You can't skip these status transitions.");
                }

                break;


            case READY:

                if (newStatus != OrderStatus.COMPLETED) {
                    throw new IllegalStateException("You can't skip these status transitions.");
                }

                if (!isFullyPaid()) {
                    throw new IllegalStateException("Payment status not paid");
                }

                break;


            case COMPLETED:

                throw new IllegalStateException("Completed order cannot be changed.");


            case CANCELLED:

                throw new IllegalStateException("Cancelled order cannot be changed.");
        }

        status = newStatus;
    }


    // Payment Methods

    public void addPayment(Payment payment) {

        if (status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Order is completed already");
        }

        if (status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is cancelled already");
        }

        if (payment == null) {
            throw new IllegalArgumentException("Payment not found");
        }

        if (payment.getStatus() != PaymentStatus.PAID
                && payment.getStatus() != PaymentStatus.FAILED) {

            throw new IllegalArgumentException("Payment must be paid or failed");
        }

        if (payment.getStatus() == PaymentStatus.PAID
                && payment.getAmount().compareTo(calculateRemainingAmount()) > 0) {

            throw new IllegalArgumentException("Payment exceeds remaining amount");
        }

        if (payments.contains(payment)) {
            throw new IllegalArgumentException("Payment already exists");
        }

        payments.add(payment);
    }


    public BigDecimal calculatePaidAmount() {

        BigDecimal amount = BigDecimal.ZERO;

        for (Payment payment : payments) {

            if (payment.getStatus() == PaymentStatus.PAID) {
                amount = amount.add(payment.getAmount());
            }
        }

        return amount;
    }


    public BigDecimal calculateRemainingAmount() {
        return calculateTotal().subtract(calculatePaidAmount());
    }


    public boolean isFullyPaid() {
        return calculateRemainingAmount().compareTo(BigDecimal.ZERO) == 0;
    }

}
