package com.cafe.Classes;

import com.cafe.Controllers.AppData;
import com.cafe.Repositories.BaseRepository;

import java.math.BigDecimal;

import static com.cafe.Controllers.AppData.ingredients;

public class Ingredients  {
    private int ingredient_id;

    private String name;
    private double lowThresHold;
    private double maxThresHold;
    private double currentWeight;
    private IngredientType type;
    private IngredientMeasuringUnits unit;
    private boolean isAvailable;



    public Ingredients(String name, double lowThresHold, double maxThresHold, IngredientType type, IngredientMeasuringUnits unit, double currentWeight, boolean isAvailable){
        this.name = name;
        this.lowThresHold = lowThresHold;
        this.maxThresHold = maxThresHold;
        this.type = type;
        this.unit = unit;
        this.currentWeight = currentWeight;
        this.isAvailable = isAvailable;


    }

    public Ingredients(int ingredient_id, String name, double lowThresHold, double maxThresHold, double currentWeight, IngredientType type, IngredientMeasuringUnits unit, boolean isAvailable) {
        this.ingredient_id = ingredient_id;
        this.name = name;
        this.lowThresHold = lowThresHold;
        this.maxThresHold = maxThresHold;
        this.currentWeight = currentWeight;
        this.type = type;
        this.unit = unit;
        this.isAvailable = isAvailable;
    }

//getters
    public int getIngredient_id() { return ingredient_id; }
    public String getName(){
        return this.name;
    }

    public double getLowThresHold() {
        return lowThresHold;
    }

    public double getMaxThresHold() {
        return maxThresHold;
    }

    public IngredientMeasuringUnits getUnit(){
        return this.unit;
    }
    public IngredientType getType(){
        return this.type;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

//setters
    public void setIngredientId(int ingredientId) {
        this.ingredient_id = ingredientId;
    }
    public void setLowThresHold(double lowThresHold) {
        this.lowThresHold = lowThresHold;
    }

    public void setMaxThresHold(double maxThresHold) {
        this.maxThresHold = maxThresHold;
    }

    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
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

    public void setAvailable(boolean available) {
        isAvailable = available;
    }


    public static boolean checkExistingingredient(String check){
        for(int i =0;i< ingredients.size();i++){
            if(ingredients.get(i).getName().equals(check)){
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return name + " (" + type +") ";
    }
}
