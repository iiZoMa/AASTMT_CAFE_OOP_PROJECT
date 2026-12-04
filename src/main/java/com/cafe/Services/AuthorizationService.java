package com.cafe.Services;

import com.cafe.Users.Admin;

public class AuthorizationService {
    public void checkAdmin(Admin admin){
        if(admin==null){
            throw new SecurityException("Only Admin can manage this");
        }

    }
}
