package com.cafe.Services;

import com.cafe.Users.Admin;
import com.cafe.Users.Employees;

public class AuthorizationService {
    public void checkAdmin(Admin admin){
        if(admin==null){
            throw new SecurityException("Only Admin can manage this");
        }

    }

    public void checkEmployee(Employees employee){
        if (employee==null){
            throw new SecurityException("Only Employee can manage this");
        }
    }

}
