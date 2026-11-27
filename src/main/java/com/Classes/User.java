package com.Classes;

public class User {

    private int userId;
    private static int nextId = 1;
    private String firstName;
    private String lastName;
    private String password;
    private String phone;
    private String role;

    public User(String firstName, String lastName, String phone, String password) {
        this.userId = nextId++;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.password = password;
        this.role = "Customer";
    }
    protected User(String role){
        this.role=role;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getUserPassword() {
        return password;
    }

    public String getUserRole() {
        return role;
    }

    public String getUserPhone() {
        return phone;
    }

    // Setters
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setUserPassword(String password) {
        this.password = password;
    }

    public void setUserPhone(String phone) {
        this.phone = phone;
    }
}