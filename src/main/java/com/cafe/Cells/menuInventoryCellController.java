package com.cafe.Cells;

import com.cafe.Classes.Ingredients;
import com.cafe.Classes.ProductIngredients;
import com.cafe.Controllers.MenuController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

import java.io.IOException;

public class menuInventoryCellController extends ListCell<ProductIngredients> {

    @FXML
    private HBox rootContainer;
    @FXML
    private Label nameLabel, categoryName, subtractAmount;
    @FXML
    private Button editItem, removeItem;
    private final MenuController controller;

    public menuInventoryCellController(MenuController controller) {
        this.controller = controller;
    }

    @Override
    protected void updateItem(ProductIngredients ingredients, boolean empty) {
        super.updateItem(ingredients, empty);

        if (empty || ingredients == null) {
            setText(null);
            setGraphic(null);
        } else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/menuInventoryCell.fxml"));
            loader.setController(this);
            try {
                rootContainer = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            Ingredients item = ingredients.getIngredient();
            nameLabel.setText(item.getName());
            categoryName.setText(item.getType().toString());
            subtractAmount.setText(String.valueOf(ingredients.getSubtractAmount()));

            setText(null);
            setGraphic(rootContainer);

            editItem.setOnAction(e -> controller.editSubtractAmount(e, ingredients));
            removeItem.setOnAction(e -> controller.unassignIngredient(e, ingredients));
        }
    }

}