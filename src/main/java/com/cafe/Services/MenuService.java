package com.cafe.Services;

import com.cafe.Classes.Category;
import com.cafe.Classes.Products;
import com.cafe.Repositories.ProductRepository;
import com.cafe.Users.Admin;

import java.util.ArrayList;

public class MenuService {
    private ProductRepository productRepository;

   public MenuService( ProductRepository productRepository){
       this.productRepository=productRepository;
   }

   public void checkAdmin(Admin admin){
       if(admin==null){
           throw new SecurityException("Only Admin can manage products");
       }

   }

    // we can add by --> products.add(new Products("Burger", 100, "Beef Burger", category));
    // we can put size by --> products.size();
    // we can deleted product by --> products.remove('place of product');
    // we can get product by --> products.get('place of product');

    public void addProduct(Admin admin,Products product){
      checkAdmin(admin);
        productRepository.addProduct(product);
    }

    public boolean removeProduct(Admin admin,int productId){
        checkAdmin(admin);
       return productRepository.removeProduct(productId);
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
}
