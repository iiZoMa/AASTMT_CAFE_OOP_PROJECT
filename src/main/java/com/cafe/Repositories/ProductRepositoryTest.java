// this class for only test

/*

package com.cafe.Repositories;

import com.cafe.Classes.*;

import java.sql.SQLException;
import java.util.ArrayList;

public class ProductRepositoryTest {
    public static void main(String[] args){
//        ProductRepository productRepository=new ProductRepository();
        try {ProductRepository productRepository=new ProductRepository();
//           productRepository.getALLProducts();
           ArrayList<Products> products = productRepository.getALLProducts();
            System.out.println("Products count: " + products.size());
           for (Products product : products) {
               System.out.println(product.getName());
               System.out.println(product.getPrice());
           }
            productRepository.close();
       }  catch(SQLException e){
           throw new RuntimeException("Failed to close database connection", e);
       }
//        productRepository.close();

    }

}


 */