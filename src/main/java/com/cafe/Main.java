package com.cafe;
import com.cafe.Classes.*;
import com.cafe.Controllers.AppData;
import com.cafe.Users.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import com.cafe.Repositories.*;
import java.math.BigDecimal;
import java.util.Collections;

import com.cafe.Database.DatabaseConnection;


public class Main extends Application{


@Override
   public void start(Stage mainStage) throws Exception {// this will be our actual main
   /* IngredientRepository ingredientRepository=new IngredientRepository();
    try {
        AppData.ingredients.setAll(ingredientRepository.getAllIngredients());
    }finally {
        ingredientRepository.close();
    }
// this is loading for Users from Database
    UserRepository userRepository=new UserRepository();
    try {
       userRepository.getAllUsers();
    }finally {
        userRepository.close();
    }
    */

        Parent root = FXMLLoader.load(getClass().getResource("/Scenes/accountCreationScene.fxml"));
        Scene scene = new Scene(root);
        mainStage.setTitle("AASTMT CAFE APP");// the title for the window
        Image windowIcon = new Image("/images/img.png");// the small icon for the window
        mainStage.getIcons().add(windowIcon);//sets the icon

        // this is a dummy database to test functions
        Collections.addAll(AppData.customer,
                new Customer("abdelrahman","ahmed","01000000001","password1"),
                new Customer("moller","ayman","01000000002","password2"),
                new Customer("Hazem","ibrahim","01000000003","password3"));
        Collections.addAll(AppData.cashier,
                new Cashier("ali","ahmed","1","1")
                );
        Collections.addAll(AppData.admin,
                new Admin("mohammed","eid","1","password2")
                );
//        Collections.addAll(AppData.ingredients,
//                new Ingredients("potato",1.1,42.0, IngredientType.FRESHPRODUCE, IngredientMeasuringUnits.KILOGRAM,42.0,true),
//                new Ingredients("rice",1.1,45.0,IngredientType.FRESHPRODUCE,IngredientMeasuringUnits.GRAM,23.0,true)
//                );
        Collections.addAll(AppData.products,
                // SYRIANSANDWICHES (4 items so horizontal scrolling triggers)
                new Products("Chicken Shawerma", new BigDecimal("70.50"), "Syrian chicken shawerma with garlic sauce", foodCategory.SYRIANSANDWICHES, "/images/shawermaPhoto.png"),
                new Products("Beef Shawerma", new BigDecimal("85.00"), "Syrian beef shawerma with tahini and pickles", foodCategory.SYRIANSANDWICHES, "/images/shawermaPhoto.png"),
                new Products("Shawerma Combo", new BigDecimal("110.00"), "Double shawerma wrap served with fries and toum", foodCategory.SYRIANSANDWICHES, "/images/shawermaPhoto.png"),
                new Products("Chicken Fajita", new BigDecimal("75.00"), "Grilled chicken strips with peppers and melted cheese", foodCategory.SYRIANSANDWICHES, "/images/shawermaPhoto.png"),

                // EGYPTIANSANDWICHES
                new Products("Taameya Sandwich", new BigDecimal("32.00"), "Egyptian falafel with salad and tahini in baladi bread", foodCategory.EGYPTIANSANDWICHES, "/images/flafelPhoto.png"),
                new Products("Alexandrian Foul Sandwich", new BigDecimal("28.00"), "Seasoned fava beans with fresh vegetables in baladi bread", foodCategory.EGYPTIANSANDWICHES, "/images/flafelPhoto.png"),

                // HOTDRINKS
                new Products("Turkish Coffee", new BigDecimal("30.00"), "Traditional rich Turkish coffee", foodCategory.HOTDRINKS, "/images/coffeePhoto.jpg"),
                new Products("Cappuccino", new BigDecimal("45.00"), "Espresso topped with steamed milk and foam", foodCategory.HOTDRINKS, "/images/coffeePhoto.jpg"),

                // COLDDRINKS
                new Products("Iced Coffee", new BigDecimal("42.00"), "Chilled coffee served over ice", foodCategory.COLDDRINKS, "/images/icedCoffeePhoto.jpg"),
                new Products("Iced Mocha", new BigDecimal("48.00"), "Cold coffee blended with chocolate and milk", foodCategory.COLDDRINKS, "/images/icedCoffeePhoto.jpg"),

                // SNACK
                new Products("Seasoned Fries", new BigDecimal("28.00"), "Crispy fries with our house seasoning", foodCategory.SNACK, "/images/friesPhoto.jpg"),
                new Products("Cheesy Fries", new BigDecimal("38.00"), "Golden fries topped with melted cheese", foodCategory.SNACK, "/images/friesPhoto.jpg"),

                // FRESHJUICE
                new Products("Orange Juice", new BigDecimal("25.00"), "Freshly squeezed baladi orange juice", foodCategory.FRESHJUICE, "/images/shawermaPhoto.png"),
                new Products("Mango Juice", new BigDecimal("35.00"), "Thick natural Egyptian mango juice", foodCategory.FRESHJUICE, "/images/shawermaPhoto.png"),
                new Products("Strawberry Juice", new BigDecimal("30.00"), "Chilled fresh strawberry blend", foodCategory.FRESHJUICE, "/images/shawermaPhoto.png"),
                new Products("Lemon Mint", new BigDecimal("22.50"), "Iced lemon juice blended with fresh mint leaves", foodCategory.FRESHJUICE, "/images/shawermaPhoto.png")
        );
        mainStage.setResizable(false);
        mainStage.setScene(scene);
        mainStage.show();
    mainStage.setResizable(false);
    }
    public static void main(String[] args) {
        
        launch(args);
    }
    }

