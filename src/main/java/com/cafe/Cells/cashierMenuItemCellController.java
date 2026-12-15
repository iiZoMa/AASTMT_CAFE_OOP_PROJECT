package com.cafe.Cells;

import com.cafe.Classes.Products;
import com.cafe.Controllers.CashierMenuOrderController;
import com.sun.scenario.effect.Effect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

public class cashierMenuItemCellController {
@FXML private ImageView productImage;
@FXML private Label nameLabel;
@FXML private Label priceLabel;
private Products product;
    CashierMenuOrderController controller;

public void setData(Products product, CashierMenuOrderController controller){
    this.product = product;
    this.controller = controller;

    nameLabel.setText(product.getName());
    priceLabel.setText(String.format("%.2f EGP",product.getPrice()));

    String path = product.getImagePath();
    if (path != null && !path.isEmpty()) {
        File file = new File(path);
        if (file.exists()) {
            productImage.setImage(new Image(file.toURI().toString()));
        } else {
            productImage.setImage(new Image(getClass().getResourceAsStream(path)));
        }
    }
}

@FXML public void handleAdd(ActionEvent e){
    controller.addToOrder(product);
}
}
