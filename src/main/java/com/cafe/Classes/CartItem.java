package com.cafe.Classes;

import java.math.BigDecimal;

public class CartItem {
    Products products;
    int quantity;

    public CartItem(Products products, int quantity) {
        this.products = products;
        this.quantity = quantity;
    }

    public Products getProducts() {
        return products;
    }

    public void setProducts(Products products) {
        this.products = products;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice(){
        return products.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
