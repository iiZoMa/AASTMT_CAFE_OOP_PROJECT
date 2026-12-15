package com.cafe.Controllers;

import com.cafe.Classes.Ingredients;
import com.cafe.Classes.Orders;
import com.cafe.Classes.Products;
import com.cafe.Users.Admin;
import com.cafe.Users.Cashier;
import com.cafe.Users.Customer;
import com.cafe.Users.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
// this will be more main " memory " since we are using methods so nothing becomes local
public class AppData {
    public static ArrayList<Customer> customer = new ArrayList<>();
    public static ArrayList<Cashier> cashier = new ArrayList<>();
    public static ArrayList<Admin> admin = new ArrayList<>();
    public static User currentuser = null;
    public static final ObservableList<Ingredients> ingredients = FXCollections.observableArrayList();
    public static ObservableList<Products> products = FXCollections.observableArrayList();
    public static ObservableList<Orders> orders = FXCollections.observableArrayList();
}
