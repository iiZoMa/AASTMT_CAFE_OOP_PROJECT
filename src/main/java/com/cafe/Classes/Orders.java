package com.cafe.Classes;
import com.cafe.Users.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class Orders {
    private Customer customer;
    private Cashier cashier;
    private int orderid;
    private OrderStatus status;
    private OrderMethod method;
    private String notes;
    private LocalDateTime CreatedAt;
    private List <OrderItems> items;




    Orders(Customer customer , Cashier cashier , int orderid , OrderMethod method , String notes ){
        this.status=OrderStatus.PENDING;
        this.customer=customer;
        this.cashier=cashier;
        this.orderid=orderid;
        this.method=method;
        this.notes=notes;
        this.CreatedAt=LocalDateTime.now();
        this.items=new ArrayList<>();
    }
    public int getOrderid(){
        return orderid;
    }
//    will complete methods when product class is fully added

    public void addItem(Products product , int quantity){
        if(product == null){
            throw new IllegalArgumentException("product can't be null");
        }
        if(quantity <= 0){
            throw new IllegalArgumentException("quantity can't be zero or negative");
        }
//        enhanced for loop used for looping through lists easier
        for(OrderItems item:items){
            if (item.getPRODUCT().getProductId()==product.getProductId()){
                item.setQuantity(item.getQuantity()+quantity);
                return;
            }

        }
        items.add(new OrderItems(product , quantity));
    }
//    void removeItem(int productId){
//        for(OrderItems item:items){
//            if (item.getPRODUCT().getProductId()==productId()){
//                item.remove
//            }
//    }

//    public void removeItem(int orderid){}
//    public void updateQuantity(int itemid,int quantity){}
   /* public BigDecimal calculateTotal(){
        for(OrderItems item:items){
            BigDecimal total;
        }
    }*/

}
