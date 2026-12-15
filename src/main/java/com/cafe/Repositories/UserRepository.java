package com.cafe.Repositories;

import com.cafe.Controllers.AppData;
import com.cafe.Users.*;
import com.cafe.Database.*;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserRepository extends BaseRepository{
    public UserRepository() throws SQLException {
        super();
    }

    public void getAllUsers() throws SQLException{

        AppData.customer.clear();
        AppData.cashier.clear();
        AppData.admin.clear();

        String sql="SELECT * FROM users";

        try (PreparedStatement ps=connection.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()){

            while (rs.next()){

                String role= rs.getString("role");

                if (role.equals("Customer")){
                    Customer customer=new Customer(
                            rs.getInt("user_id"),
                            rs.getString("f_name"),
                            rs.getString("l_name"),
                            rs.getString("phone"),
                            rs.getString("password"));
                    AppData.customer.add(customer);
                }

                else if (role.equals("Cashier")){

                    Cashier cashier= new Cashier(
                            rs.getInt("user_id"),
                            rs.getString("f_name"),
                            rs.getString("l_name"),
                            rs.getString("phone"),
                            rs.getString("password"));

                    AppData.cashier.add(cashier);
                }

                else if (role.equals("Admin")){

                    Admin admin=new Admin(
                            rs.getInt("user_id"),
                            rs.getString("f_name"),
                            rs.getString("l_name"),
                            rs.getString("phone"),
                            rs.getString("password"));

                    AppData.admin.add(admin);
                }

            }
        }
    }


    public void addUser(User user) throws SQLException{
        String sql="INSERT INTO users (f_name,l_name,phone,password,role) "+
                "VALUES (?,?,?,?,?)";

        try(PreparedStatement ps=connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,user.getFirstName());
            ps.setString(2,user.getLastName());
            ps.setString(3,user.getPhone());
            ps.setString(4,user.getPassword());
            ps.setString(5,user.getRole());

            ps.executeUpdate();

            try (ResultSet rs=ps.getGeneratedKeys()){
                if (rs.next()) {
                    user.setUserId(rs.getInt(1));
                }
            }
        }
    }


    public boolean phoneExists(String phone) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE phone = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


}
