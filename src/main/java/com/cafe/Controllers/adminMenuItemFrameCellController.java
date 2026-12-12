package com.cafe.Controllers;

import com.cafe.Classes.Products;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;

public class adminMenuItemFrameCellController {
    @FXML private ImageView productImage;
    @FXML private Label nameLabel,priceLabel;
    @FXML private Button editButton;

    public void setData(Products product,MenuController controller){
        nameLabel.setText(product.getName());
        priceLabel.setText(product.getPrice()+" EGP");
        productImage.setImage(new Image(product.getImagePath()));
        //editButton.setOnAction(event -> controller.openEditPop(product);

    }

}
