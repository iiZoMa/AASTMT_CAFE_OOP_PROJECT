package com.cafe.Users;

public class Customer extends User {
    private static int CustomerNextId = 0;
    private final int CustomerId;
    public Customer(String firstName, String lastName, String phone, String password){
        super(firstName, lastName,phone,password,"Customer");
        this.CustomerId=CustomerNextId++;
    }
    public Customer(int customerId,String firstName, String lastName, String phone, String password){
        super(customerId, firstName, lastName, phone, password, "Customer");
        this.CustomerId=customerId;
    }
    public int getCustomerId(){
        return CustomerId;
    }
    public static int getGlobalId(){
        return CustomerNextId;
    }
}
