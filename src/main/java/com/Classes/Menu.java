package com.Classes;
import java.lang.reflect.Array;
import java.util.ArrayList;

public class Menu {
    // only declare the table
    private ArrayList<Products> products;

    public Menu() {
        // make object in memory
        products = new ArrayList<>();
    }

    // we can add by --> products.add(new Products("Burger", 100, "Beef Burger", category));
    // we can put size by --> products.size();
    // we can deleted product by --> products.remove('place of product');
    // we can get product by --> products.get('place of product');

     public void addProduct(Products product){
        products.add(product);
     }

     public boolean removeProduct(int productId){
        for (int id=0;id<products.size();id++){
            if (products.get(id).getProductId()==productId){
                products.remove(id);
                return true;
            }
        } 
        return false;

     }

     public Products getProductById(int productId){
        for (int id=0; id<products.size();id++){
            if(products.get(id).getProductId()==productId){
                return products.get(id);
            }
        }
        return null;
    }

    public ArrayList<Products> getALlProducts(){
        return products;
    }

    public  ArrayList<Products> getAvailableProducts(){
        ArrayList<Products> availableProducts=new ArrayList<>();

        for (int id=0;id<products.size();id++){
            if (products.get(id).isAvailable()) {
                availableProducts.add(products.get(id));
            }
        }
      return availableProducts;
    }

    public ArrayList<Products> getProductsByCategory(Category category){
        ArrayList<Products> ProductsByCategory=new ArrayList<>();

        for (int id=0;id< products.size();id++){
            if (products.get(id).getCategory().getCategoryId()==category.getCategoryId()){
                ProductsByCategory.add(products.get(id));
            }
        }
        return ProductsByCategory;
    }

}
