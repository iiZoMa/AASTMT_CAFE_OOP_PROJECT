package com.cafe.Cells;

import com.cafe.Classes.Category;
import com.cafe.Classes.Ingredients;
import com.cafe.Controllers.AppData;
import com.cafe.Controllers.InventoryController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

import java.io.IOException;

public class inventoryItemCell extends ListCell<Ingredients> {
    @FXML
    private HBox rootContainer;
    @FXML
    private Label nameLabel;
    @FXML
    private Label categoryName;
    @FXML private Button editItem,removeItem;
    private final InventoryController controller;

    public inventoryItemCell(InventoryController controller) {
        this.controller = controller;
    }

    @Override
    protected void updateItem(Ingredients ingredients,boolean empty){
        super.updateItem(ingredients,empty);

        if(empty||ingredients == null){
            setText(null);
            setGraphic(null);
        }else{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/inventoryItemCell.fxml"));
            loader.setController(this);
            try {
                rootContainer = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            nameLabel.setText(ingredients.getName());
            categoryName.setText(ingredients.getType().toString());
            setText(null);
            setGraphic(rootContainer);
            editItem.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent e) {
                    controller.editItemButton(e,ingredients);
                }
            });
            removeItem.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent e) {
                    controller.deleteIngredient(e,ingredients);
                }
            });

        }

    }

}
