package com.cafe.Users;

public abstract class Employees extends User {
    protected Employees(String firstName, String lastName, String phone, String password,String role){
        super(firstName, lastName, phone, password, role);
    }

}
