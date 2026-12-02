package com.cafe.Classes;

import java.math.BigDecimal;

public class OrderItems {
    final private Products PRODUCT;
    private int quantity;
    private BigDecimal itemPrice;

//constructor
    OrderItems(Products product , int quantity ){
        this.quantity=quantity;
        this.PRODUCT =product;
        this.itemPrice=PRODUCT.getPrice();
    }
    int getQuantity(){return quantity;}
    Products getPRODUCT(){return PRODUCT;}

    void setQuantity(int quantity){
        this.quantity+=quantity;
    }

    BigDecimal getSubtotal(){
        return itemPrice.multiply(BigDecimal.valueOf(quantity));
    }
    Products getProduct(){
        return PRODUCT;
    }
    BigDecimal getItemPrice(){
        return itemPrice;
    }



}
