package com.cafe.Users;

public class Admin extends Employees {
    private static int AdminNextId = 1;
    private final int AdminId;
    public Admin(String firstName, String lastName, String phone, String password){
        super(firstName, lastName,phone,password,"Admin");
        this.AdminId=AdminNextId++;
    }

    public Admin(int adminId,String firstName, String lastName, String phone, String password){
        super(firstName, lastName,phone,password,"Admin");
        this.AdminId=adminId;
    }

    public int getAdminId(){
        return AdminId;
    }
}
