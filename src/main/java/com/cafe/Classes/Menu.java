package com.cafe.Classes;

public class Menu {
    public int item_id;
    public String name;
    public String category;
    public double price;
    public boolean manual_override;// for making the item available or not
    public static int publicMenuId=0;
    Menu(String name, String category, float price){
        this.name = name;
        this.category = category;
        this.price = price;
        item_id = publicMenuId;
        publicMenuId++;
        this.manual_override=false;
    }
}
