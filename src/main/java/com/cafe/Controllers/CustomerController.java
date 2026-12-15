package com.cafe.Controllers;

import com.cafe.Users.Customer;
import com.cafe.Classes.Products;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;


public class CustomerController extends PrimaryController {
    @FXML
    private Label nameLabel;
    @FXML
    private Button signoutButton;
    @FXML
    private HBox featuredProducts;

    @FXML
    public void initialize() {
        if (AppData.currentuser != null) {
            displayName(AppData.currentuser.getFirstName());
        }
        showFeaturedProducts();
    }

    public void displayName(String name){
        nameLabel.setText("Hello " + name);
    }

    private void showFeaturedProducts() {
        featuredProducts.getChildren().clear();
        int shown = 0;
        for (Products product : AppData.products) {
            if (!product.isAvailable()) {
                continue;
            }
            featuredProducts.getChildren().add(createFeaturedCard(product));
            if (++shown == 3) {
                break;
            }
        }
        if (shown == 0) {
            Label emptyMessage = new Label("No products are available right now.");
            emptyMessage.setStyle("-fx-text-fill: #78879a;");
            featuredProducts.getChildren().add(emptyMessage);
        }
    }

    private VBox createFeaturedCard(Products product) {
        ImageView image = new ImageView();
        image.setFitWidth(132);
        image.setFitHeight(68);
        image.setPreserveRatio(true);

        String imagePath = product.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                File file = new File(imagePath);
                if (file.exists()) {
                    image.setImage(new Image(file.toURI().toString()));
                } else if (getClass().getResource(imagePath) != null) {
                    image.setImage(new Image(getClass().getResource(imagePath).toExternalForm()));
                }
            } catch (RuntimeException ignored) {
                image.setImage(null);
            }
        }

        Label name = new Label(product.getName());
        name.setWrapText(true);
        name.setAlignment(Pos.CENTER);
        name.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #243247;");
        Label price = new Label(String.format("%.2f EGP", product.getPrice()));
        price.setStyle("-fx-font-size: 11px; -fx-text-fill: #287a63;");

        VBox card = new VBox(6, image, name, price);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefSize(164, 132);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #e5eaf0; -fx-border-radius: 10;");
        return card;
    }

    public void signout(ActionEvent e) throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Sign out?");
        alert.setHeaderText("You are about to sign out!");
        alert.setContentText("Are you sure you want to proceed?");


        if(alert.showAndWait().get() == ButtonType.OK){
            AppData.currentuser = null;
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/accountCreationScene.fxml"));
            switchScene(e,loader);
        }


    }

    public void accessOptions(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/CustomerMenu.fxml"));
        switchScene(e, loader);
    }

}
