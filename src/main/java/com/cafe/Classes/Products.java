package com.cafe.Classes;

public class Products {
    private final int productId;
    private static int productNextId = 1;

    private String name;
    private double price;
    private String description;
    private boolean isAvailable;
    private Category category;

    public Products(String name, double price ,String description, Category category){
        this.name=name;
        this.price=price;
        this.description=description;
        this.category=category;
        isAvailable=true;
        productId=productNextId++;
    }

    public boolean isAvailable() { return isAvailable; }

    //Getters
    public  String getName(){
        return name;
    }

    public  double getPrice(){
        return price;
    }

    public  Category getCategory(){
        return category;
    }

    public int getProductId() { return productId; }

    public String getDescription() { return description; }

    //Setters
    public void setName(String name){
        this.name=name;
    }

    public void setPrice(double price){
        this.price=price;
    }

    public void setDescription(String description){
        this.description=description;
    }

    public void setCategory(Category category){
        this.category=category;
    }

    public void setAvailable(boolean isAvailable){
        this.isAvailable=isAvailable;
    }


}
