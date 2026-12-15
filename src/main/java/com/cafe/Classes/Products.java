package com.cafe.Classes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Products {
    private  int productId;
//    private static int productNextId = 1;
    private List<ProductIngredients> ingredientsAssigned;

    private String name;
    private BigDecimal price;
    private String description;
    private boolean isAvailable;
    private String imagePath;
    private foodCategory category;

    //  Create new Product
    public Products(String name, BigDecimal price , String description,foodCategory category,String imagePath){
        this.name=name;
        this.price=price;
        this.description=description;
        this.category=category;
        this.imagePath = imagePath;
        this.isAvailable=true;
//        productId=productNextId++;
        this.ingredientsAssigned = new ArrayList<>();
    }

    // create object from product is already in Database
    public Products(int productId, String name, BigDecimal price,
                    String description, foodCategory category, String imagePath,boolean isAvailable) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.description = description;
        this.category = category;
        this.imagePath = imagePath;
        this.isAvailable = isAvailable;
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

    public List<ProductIngredients> getIngredientsAssigned(){
        return ingredientsAssigned;
    }

    //Setters

    public void setProductId(int productId) { this.productId = productId; }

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


    public void assignIngredient(ProductIngredients ingredient){
        ingredientsAssigned.add(ingredient);
    }

    public void removeIngredient(ProductIngredients ingredient){
        ingredientsAssigned.remove(ingredient);
    }

}
