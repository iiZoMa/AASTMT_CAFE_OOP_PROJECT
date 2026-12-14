package com.cafe.Controllers;

import com.cafe.Classes.Products;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;

import java.io.File;

public class adminMenuItemFrameCellController {
    @FXML private ImageView productImage;
    @FXML private Label nameLabel,priceLabel;
    @FXML private Button editButton;

    public void setData(Products product,MenuController controller){
        nameLabel.setText(product.getName());
        priceLabel.setText(String.format("%.2f EGP", product.getPrice()));

        String path = product.getImagePath();
        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) {
                productImage.setImage(new Image(file.toURI().toString()));
            } else {
                productImage.setImage(new Image(getClass().getResourceAsStream(path)));
            }
        }

        editButton.setOnAction(event -> controller.openEditPop(product));

    }

}
