package com.cafe.Classes;

public class Ingredients {
    private int id;
    private static int globalid=0;
    private String name;
    private double weight;
    private double lowThresHold;
    private double maxThresHold;
    private IngredientType type;
    private IngredientMeasuringUnits unit;


    public Ingredients(String name, double weight, double lowThresHold,double maxThresHold,IngredientType type,IngredientMeasuringUnits unit){
        this.name = name;
        this.weight=weight;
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

    public double getWeight(){
        return this.weight;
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

}
