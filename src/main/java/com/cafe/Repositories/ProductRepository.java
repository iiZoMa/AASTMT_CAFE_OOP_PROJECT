package com.cafe.Repositories;

import com.cafe.Classes.*;
import com.cafe.Users.Admin;

import java.math.BigDecimal;
import java.util.ArrayList;

public class ProductRepository {
    private ArrayList<Products> products;
    public ProductRepository() {
        products = new ArrayList<>();
    }

    public boolean removeProduct(int productId) {
        for (int id=0;id<products.size();id++){
            if (products.get(id).getProductId()==productId){
                products.remove(id);
                return true;
            }
        }
        return false;

    }

    public void addProduct(Products product){
        products.add(product);
    }

    public ArrayList<Products> getALlProducts(){
        return products;
    }

    public Products getProductById(int productId){
        for (int id=0; id<products.size();id++){
            if(products.get(id).getProductId()==productId){
                return products.get(id);
            }
        }
        return null;
    }

    public Products updateProduct(int productID, String name, BigDecimal price , String description, boolean isAvailable,foodCategory category ){

        for (int id=0; id <products.size();id++){
            if(products.get(id).getProductId()==productID){
                products.get(id).setName(name);
                products.get(id).setAvailable(isAvailable);
                products.get(id).setPrice(price);
                products.get(id).setDescription(description);
                products.get(id).setCategory(category);
                return products.get(id);
            }
        }
        return null;
    }

}