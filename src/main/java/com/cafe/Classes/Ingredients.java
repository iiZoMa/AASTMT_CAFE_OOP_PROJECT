package com.cafe.Classes;

import com.cafe.Controllers.AppData;

import static com.cafe.Controllers.AppData.ingredients;

public class Ingredients {
    private int id;
    private static int globalid=0;
    private String name;
    private double lowThresHold;
    private double maxThresHold;
    private IngredientType type;
    private IngredientMeasuringUnits unit;


    public Ingredients(String name, double lowThresHold,double maxThresHold,IngredientType type,IngredientMeasuringUnits unit){
        this.name = name;
        this.lowThresHold = lowThresHold;
        this.maxThresHold = maxThresHold;
        this.type = type;
        this.unit = unit;
        this.id = globalid;
        globalid++;
    }
    public String getName(){
        return this.name;
    }

    public double getLowThresHold(){
        return this.lowThresHold;
    }
    public double getMaxThresHold(){
        return this.maxThresHold;
    }
    public IngredientMeasuringUnits getUnit(){
        return this.unit;
    }
    public IngredientType getType(){
        return this.type;
    }

    public void setLowThresHold(double value){
        this.lowThresHold = value;
    }
    public void setMaxThresHold(double value){
        this.maxThresHold = value;
    }
    public void setName(String name){
        this.name = name;
    }
    public void setType(IngredientType type){
        this.type = type;
    }
    public void setUnit(IngredientMeasuringUnits unit){
        this.unit = unit;
    }


    public static boolean checkExistingingredient(String check){
        for(int i =0;i< ingredients.size();i++){
            if(ingredients.get(i).getName().equals(check)){
                return false;
            }
        }
        return true;
    }

}
