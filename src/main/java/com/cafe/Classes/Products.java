package com.cafe.Classes;

import javafx.fxml.FXML;
import javafx.scene.image.Image;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Products {
    private final int productId;
    private static int productNextId = 1;
    private List<Ingredients> ingredientsAssigned;

    private String name;
    private BigDecimal price;
    private String description;
    private boolean isAvailable;
    private Category category_;
    private String imagePath;
    private foodCategory category;


    public Products(String name, BigDecimal price , String description,foodCategory category,String imagePath){
        this.name=name;
        this.price=price;
        this.description=description;
        this.category=category;
        this.imagePath = imagePath;
        isAvailable=true;
        productId=productNextId++;
        this.ingredientsAssigned = new ArrayList<>();
    }

    public boolean isAvailable() { return isAvailable; }

    //Getters
    public  String getName(){
        return name;
    }

    public BigDecimal getPrice(){
        return price;
    }

    public  foodCategory getCategory(){
        return category;
    }

    public int getProductId() { return productId; }

    public String getDescription() { return description; }
    public  String getImagePath(){
        return imagePath;
    }

    public List<Ingredients> getIngredientsAssigned(){
        return ingredientsAssigned;
    }

    //Setters
    public void setName(String name){
        this.name=name;
    }

    public void setPrice(BigDecimal price){
        this.price=price;
    }

    public void setDescription(String description){
        this.description=description;
    }

    public void setCategory(foodCategory category){
        this.category=category;
    }

    public void setAvailable(boolean isAvailable){
        this.isAvailable=isAvailable;
    }
    public void setImagePath(String imagePath){
        this.imagePath = imagePath;
    }


    public void assignIngredient(Ingredients ingredient){
        ingredientsAssigned.add(ingredient);
    }

    public void removeIngredient(Ingredients ingredient){
        ingredientsAssigned.remove(ingredient);
    }
}
