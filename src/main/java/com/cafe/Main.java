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
// this is loading for Users from Database
    UserRepository userRepository=new UserRepository();
    try {
       userRepository.getAllUsers();
    }finally {
        userRepository.close();
    }

// this is loading for Ingredients from Database
    IngredientRepository ingredientRepository=new IngredientRepository();
    try {
        AppData.ingredients.setAll(ingredientRepository.getAllIngredients());
    }finally {
        ingredientRepository.close();
    }

// this is loading for Products from Database
    ProductRepository productRepository=new ProductRepository();
    try {
        AppData.products.setAll(productRepository.getALLProducts());
    }finally {
        productRepository.close();
    }

    // this is loading for Orders from Database
    OrderRepository orderRepository=new OrderRepository();
    try {
        AppData.orders.setAll(orderRepository.getAllOrders());
    }finally {
        orderRepository.close();
    }

        Parent root = FXMLLoader.load(getClass().getResource("/Scenes/accountCreationScene.fxml"));
        Scene scene = new Scene(root, 980, 640);
        if (getClass().getResource("/styles/app.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        }
        mainStage.setTitle("AASTMT CAFE APP");// the title for the window
        Image windowIcon = new Image("/images/img.png");// the small icon for the window
        mainStage.getIcons().add(windowIcon);//sets the icon


        mainStage.setResizable(true);
        mainStage.setMinWidth(760);
        mainStage.setMinHeight(520);
        mainStage.setScene(scene);
        mainStage.show();
    }
    public static void main(String[] args) {
        
        launch(args);
    }
    }

