package com.cafe.Users;

public abstract class User {

    private int userId;
    private String firstName;
    private String lastName;
    private String password;
    private String phone;
    private String role;

    protected User(int userId,String firstName, String lastName, String phone, String password,String role) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }
    protected User(String firstName, String lastName, String phone, String password,String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public boolean checkPassword(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    // Getters

    public String getFirstName() {
        return firstName;
    }

    public String getFullName(){
        return firstName +" "+ lastName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRole() {
        return role;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword(){return password;}

    public int getUserId() { return userId; }

    // Setters
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setUserId(int userId) { this.userId = userId; }
}