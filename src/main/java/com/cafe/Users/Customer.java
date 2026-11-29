package com.cafe.Users;

public class Customer extends User {
    private static int CustomerNextId = 1;
    private final int CustomerId;
    public Customer(String firstName, String lastName, String phone, String password){
        super(firstName, lastName,phone,password,"Customer");
        this.CustomerId=CustomerNextId++;
    }
    public int getCustomerId(){
        return CustomerId;
    }
}
