package com.cafe;
import com.cafe.Classes.IngredientMeasuringUnits;
import com.cafe.Classes.IngredientType;
import com.cafe.Classes.Ingredients;
import com.cafe.Classes.Products;
import com.cafe.Controllers.AppData;
import com.cafe.Users.Admin;
import com.cafe.Users.Cashier;
import com.cafe.Users.Customer;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.math.BigDecimal;
import java.util.Collections;


public class Main extends Application{
    @Override
    public void start(Stage mainStage) throws Exception {// this will be our actual main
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
                new Cashier("ali","ahmed","1234567911","password1")
                );
        Collections.addAll(AppData.admin,
                new Admin("mohammed","eid","1","password2")
                );
        Collections.addAll(AppData.ingredients,
                new Ingredients("potato",1.1,42.0, IngredientType.FRESHPRODUCE, IngredientMeasuringUnits.KILOGRAM),
                new Ingredients("rice",1.0,145.0,IngredientType.FRESHPRODUCE,IngredientMeasuringUnits.GRAM)
                );
        Collections.addAll(AppData.products,
                new Products("Chicken Shawerma",new BigDecimal(70.50)),"Syrian chicken shawerma with garlic sauce"
                )

        mainStage.setScene(scene);
        mainStage.show();
    }
    public static void main(String[] args) {

        launch(args);
    }
    }

