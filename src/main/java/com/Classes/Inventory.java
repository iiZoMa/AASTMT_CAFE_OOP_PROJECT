package com.Classes;

public class Inventory {
    public int material_id;
    public String material_name;
    public double stock_quantity;
    public double min_threshold;
    public String unit;
    public float unit_center;
    public int publicInventoryID=0;
    Inventory(String material_name,double stock_quantity,double min_threshold,String unit,float unit_code){
        this.material_name = material_name;
        this.stock_quantity = stock_quantity;
        this.min_threshold=min_threshold;
        this.unit = unit;
        this.unit_center = unit_center;
        material_id = publicInventoryID;
        publicInventoryID++;
    }
}
