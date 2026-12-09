package com.cafe.Repositories;

import com.cafe.Classes.*;
import java.util.ArrayList;

public class OrderRepository {
    private ArrayList<Orders> orders;

    public OrderRepository(){
        this.orders=new  ArrayList<>();
    }

    public void addOrder(Orders order){

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        for(int id=0;id< orders.size();id++){
           if(orders.get(id).getOrderid()==order.getOrderid()){
               throw new IllegalArgumentException("Order already exists");
           }
       }

        orders.add(order);
    }


    public boolean removeOrder(int orderId){
        for (int id=0;id< orders.size();id++){
            if (orders.get(id).getOrderid()==orderId){
                orders.remove(id);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Orders> getAllOrders(){
        return new ArrayList<>(orders);
    }

    public Orders getOrderById(int orderId){
        for (int id=0;id<orders.size();id++){
            if (orders.get(id).getOrderid()==orderId){
                return orders.get(id);
            }
        }
        return null;
    }




}
