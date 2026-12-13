package com.cafe.Classes;

import java.math.BigDecimal;

public class ProductIngredients {
    private Ingredients ingredient;
    private double subtractAmount;

    public ProductIngredients(Ingredients ingredient, double subtractAmount) {
        this.ingredient = ingredient;
        this.subtractAmount = subtractAmount;
    }

    public Ingredients getIngredient() {
        return ingredient;
    }

    public double getSubtractAmount() {
        return subtractAmount;
    }

    public void setIngredient(Ingredients ingredient) {
        this.ingredient = ingredient;
    }

    public void setSubtractAmount(double subtractAmount) {
        this.subtractAmount = subtractAmount;
    }

}
