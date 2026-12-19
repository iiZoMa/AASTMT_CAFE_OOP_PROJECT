package com.cafe.Cells;

import com.cafe.Classes.Products;
import com.cafe.Controllers.CashierMenuOrderController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

public class cashierMenuItemCellController {
    @FXML private ImageView productImage;
    @FXML private Label nameLabel;
    @FXML private Label descLabel;
    @FXML private Label priceLabel;
    private Products product;
    CashierMenuOrderController controller;

    public void setData(Products product, CashierMenuOrderController controller) {
        this.product = product;
        this.controller = controller;

        nameLabel.setText(product.getName());
        priceLabel.setText(String.format("%.2f EGP", product.getPrice()));
        if (descLabel != null) {
            String desc = (product.getDescription() != null && !product.getDescription().isBlank())
                    ? product.getDescription()
                    : (product.getCategory() != null ? product.getCategory().toString() : "Freshly prepared");
            descLabel.setText(desc);
        }

        String path = product.getImagePath();
        if (path != null && !path.isEmpty()) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    productImage.setImage(new Image(file.toURI().toString()));
                } else if (getClass().getResource(path) != null) {
                    productImage.setImage(new Image(getClass().getResource(path).toExternalForm()));
                }
            } catch (RuntimeException ignored) {
                productImage.setImage(null);
            }
        }
    }

    @FXML
    public void handleAdd(ActionEvent e) {
        controller.addToOrder(product);
    }
}
