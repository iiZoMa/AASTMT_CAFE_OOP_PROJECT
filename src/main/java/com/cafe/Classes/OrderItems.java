package com.cafe.Classes;

import java.math.BigDecimal;

public class OrderItems {
    final private Products PRODUCT;
    private int quantity;
   final private BigDecimal itemPrice;

//constructor
   public OrderItems(Products product , int quantity ){
// Check If Product is Null Or quantity is Negative or zero
       if (product==null){
           throw new IllegalArgumentException("product not found");
       }
       if (quantity<=0){
           throw new IllegalArgumentException("Quantity must be more than zero");
       }
       if (product.getPrice()==null){
           throw new IllegalArgumentException("Price of product not found");
       }

        this.quantity=quantity;
        this.PRODUCT =product;
        this.itemPrice=PRODUCT.getPrice();
    }
    public OrderItems(Products product, int quantity, BigDecimal itemPrice) {
        if (product == null || itemPrice == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid order item data");
        }

        this.PRODUCT = product;
        this.quantity = quantity;
        this.itemPrice = itemPrice;
    }

    //Getters
    public int getQuantity(){return quantity;}

    public Products getProduct(){return PRODUCT;}

    public BigDecimal getSubtotal(){
        return itemPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getItemPrice(){return itemPrice;}

    //Setters
     public void setQuantity(int quantity){
        // Check If user set Negative number or zero
        if (quantity<=0){
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        this.quantity=quantity;
    }



}
