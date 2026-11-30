package com.cafe.Classes;

public class Category {
    private final  int categoryId;
    private static int categoryNextId=1;

    private String name;
//    PRIVATE String description;


    public Category(String name){
        this.name=name;
        categoryId=categoryNextId++;
    }

    // getters
    public String getName(){ return name; }

    public int getCategoryId(){ return categoryId; }

    //Setters
    public void setName(String name){
        this.name=name;
    }



}
