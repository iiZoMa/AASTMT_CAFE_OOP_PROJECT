/*package com.cafe.Services;

import com.cafe.Classes.*;
import com.cafe.Repositories.*;
import com.cafe.Users.*;

import java.math.BigDecimal;
import java.util.ArrayList;

public class MenuService {
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private final AuthorizationService auth = new AuthorizationService();

    public MenuService(ProductRepository productRepository,CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }



    // we can add by --> products.add(new Products("Burger", 100, "Beef Burger", category));
    // we can put size by --> products.size();
    // we can deleted product by --> products.remove('place of product');
    // we can get product by --> products.get('place of product');

    public void addProduct(Admin admin,Products product){
      auth.checkAdmin(admin);

      if (product.getCategory() == null || categoryRepository.getCategoryById(product.getCategory().getCategoryId()) == null) {
            throw new IllegalArgumentException("Category does not exist");
        }

        productRepository.addProduct(product);
    }

    public boolean removeProduct(Admin admin,int productId){
        auth.checkAdmin(admin);
       return productRepository.removeProduct(productId);
    }

    public Products updateProduct(Admin admin, int productID, String name, BigDecimal price , String description, boolean isAvailable, Category category ){
        auth.checkAdmin(admin);
        return productRepository.updateProduct(productID,name,price,description,isAvailable,category);

    }

    public ArrayList<Products> getAllProducts(){
        return productRepository.getALlProducts();
    }

    public ArrayList<Products> getAvailableProducts(){
        ArrayList<Products> availableProducts=new ArrayList<>();
        ArrayList<Products> products = productRepository.getALlProducts();

        for (int id=0;id<products.size();id++){
            if (products.get(id).isAvailable()) {
                availableProducts.add(products.get(id));
            }
        }
        return availableProducts;
    }


    public ArrayList<Products> getProductsByCategory(Category category){
        ArrayList<Products> productsByCategory=new ArrayList<>();
        ArrayList<Products> products = productRepository.getALlProducts();

        for (int id=0;id< products.size();id++){

            if (products.get(id).getCategory().getCategoryId()==category.getCategoryId()){
                productsByCategory.add(products.get(id));
            }
        }
        return productsByCategory;
    }


}*/
