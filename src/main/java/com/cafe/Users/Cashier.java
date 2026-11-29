package com.cafe.Users;

public class Cashier extends Employees {
    private static int CashierNextId = 1;
    private final int CashierId;
    public Cashier(String firstName, String lastName, String phone, String password){
        super(firstName, lastName,phone,password,"Cashier");
        this.CashierId=CashierNextId++;
    }
    public int getCashierId(){
        return CashierId;
    }
}
