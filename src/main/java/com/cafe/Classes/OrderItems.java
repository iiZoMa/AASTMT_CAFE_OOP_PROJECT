package com.cafe.Classes;

public class OrderItems {
    private Products product;

    private int quantity;
    public int order_item_id;
    public double subtotal;
    public double cost_subtotal;
    public static int globalOrderitem=0;
    OrderItems(int quantity){
        this.quantity = quantity;
        subtotal = 0.0;
        cost_subtotal=0.0;
        order_item_id=globalOrderitem;
        globalOrderitem++;
    }
}
