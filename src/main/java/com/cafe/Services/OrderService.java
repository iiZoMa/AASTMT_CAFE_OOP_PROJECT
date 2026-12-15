package com.cafe.Services;

import com.cafe.Classes.*;
import com.cafe.Repositories.*;
import com.cafe.Users.*;

import java.sql.SQLException;
import java.util.ArrayList;

public class OrderService {
    private OrderRepository orderRepository;
    private AuthorizationService auth;

    public OrderService(OrderRepository orderRepository,AuthorizationService auth){
        this.orderRepository= orderRepository;
        this.auth= auth;
    }

    public void addOrder( Orders order) throws SQLException {

        orderRepository.addOrder(order);
    }

    public boolean removeOrder(Admin admin,int orderId){
        auth.checkAdmin(admin);
       return orderRepository.removeOrder(orderId);
    }

    public ArrayList<Orders> getAllOrders(Employees employee){
        auth.checkEmployee(employee);
        return orderRepository.getAllOrders();
    }


}
