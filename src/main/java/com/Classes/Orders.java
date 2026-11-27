package com.Classes;
import java.time.LocalDateTime;

public class Orders {
    Customer customer;
    Cashier cashier;
    private int orderid;

    private OrderStatus status;
    private OrderMethod method;
    String notes;
    LocalDateTime CreatedAt;




    Orders(){
        this.status=OrderStatus.PENDING;
    }
}
