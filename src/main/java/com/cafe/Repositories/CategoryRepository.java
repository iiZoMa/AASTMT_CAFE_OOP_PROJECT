package com.cafe.Repositories;

import com.cafe.Classes.*;
import java.util.ArrayList;

public class CategoryRepository {
    private ArrayList<Category> categories;

    public CategoryRepository(){
        categories=new ArrayList<>();
    }

    public void addCategory(Category category){
        categories.add(category);
    }

    public boolean removeCategory(int categoryId){
        for (int id=0;id<categories.size();id++){
            if (categories.get(id).getCategoryId()==categoryId){
                categories.remove(id);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Category> getAllCategories(){
            return categories;
    }

    public Category getCategoryById(int categoryId){
        for (int id=0;id<categories.size();id++){
            if (categories.get(id).getCategoryId()==categoryId){
                return categories.get(id);
            }
        }
        return null;
    }

    public Category updateCategory(int categoryId, String name){
        for (int id=0;id<categories.size();id++){
            if (categories.get(id).getCategoryId()==categoryId){
                categories.get(id).setName(name);
                return categories.get(id);
            }
        }
        return null;
    }

    public boolean isCategoryNameExists(String name){
        for (int id=0;id<categories.size();id++){
            if (categories.get(id).getName().equalsIgnoreCase(name)){
                return true;
            }
        }
        return false;
    }

}
