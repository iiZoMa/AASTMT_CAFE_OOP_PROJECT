package com.cafe.Repositories;

import com.cafe.Classes.*;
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

}
