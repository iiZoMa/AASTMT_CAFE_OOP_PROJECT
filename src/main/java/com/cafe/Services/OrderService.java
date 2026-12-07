package com.cafe.Services;

import com.cafe.Classes.*;
import com.cafe.Repositories.*;
import com.cafe.Users.*;

import java.util.ArrayList;

public class OrderService {
    private OrderRepository orderRepository;
    private AuthorizationService auth;

    public OrderService(OrderRepository orderRepository,
                        AuthorizationService auth){
        this.orderRepository= orderRepository;
        this.auth= auth;
    }

    public void addOrder(Admin admin, Orders order){
        auth.checkAdmin(admin);
        orderRepository.addOrder(order);
    }

    public boolean removeOrder(Admin admin,int orderId){
        auth.checkAdmin(admin);
       return orderRepository.removeOrder(orderId);
    }

    public ArrayList<Orders> getAllOrders(){
        return orderRepository.getAllOrders();
    }

    public Orders getOrderById(int orderId){
        return orderRepository.getOrderById(orderId);
    }
}
