/*package com.cafe.Services;

import com.cafe.Classes.*;

import com.cafe.Repositories.CategoryRepository;
import com.cafe.Users.Admin;

import java.util.ArrayList;

public class CategoryService {
    private CategoryRepository categoryRepository;
    private final AuthorizationService auth = new AuthorizationService();

    public CategoryService( CategoryRepository categoryRepository){
        this.categoryRepository=categoryRepository;
    }


    public void addCategory(Admin admin, Category category) {
        auth.checkAdmin(admin);

        if (categoryRepository.isCategoryNameExists(category.getName())){
            throw new IllegalArgumentException("Category name already exists");
        }

     categoryRepository.addCategory(category);
    }

    public boolean removeCategory(Admin admin, int categoryId) {
        auth.checkAdmin(admin);
        return categoryRepository.removeCategory(categoryId);
    }

    public ArrayList<Category> getAllCategories() {
        return categoryRepository.getAllCategories();
    }

    public Category getCategoryById(int categoryId){
        return categoryRepository.getCategoryById(categoryId);
    }

    public Category updateCategory(Admin admin,int categoryId, String name){
        auth.checkAdmin(admin);
        return categoryRepository.updateCategory(categoryId,name);
    }

    public boolean isCategoryNameExists(String name){
         return categoryRepository.isCategoryNameExists(name);
    }



}
*/