package com.cafe.Classes;

public class Orders {
    private int order_id;
    private static int nextOrderId=1;
    private String order_method;
    private String payment_method;
    private String order_status;
    private double total_amount;
    private int created_at;


    Orders(String order_method,String payment_method,String order_status){
        this.order_method=order_method;
        this.payment_method = payment_method;
        this.order_status = "pending";
        this.total_amount = 0.0;
    }

}
