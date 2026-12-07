package com.cafe.Controllers;

import com.cafe.Classes.IngredientMeasuringUnits;
import com.cafe.Classes.IngredientType;
import com.cafe.Classes.Ingredients;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import com.cafe.Cells.inventoryItemCell;

public class InventoryController extends PrimaryController{

    @FXML
    private ListView<Ingredients> inventoryListView;
    @FXML
    private ChoiceBox<IngredientType> foodType;
    @FXML
    private  ChoiceBox<IngredientMeasuringUnits> measuringUnitChoice;

    @FXML
    public void initialize(){
        inventoryListView.setItems(AppData.ingredients);
        inventoryListView.setCellFactory(listView -> new inventoryItemCell());
        foodType.getItems().setAll(IngredientType.values());
        measuringUnitChoice.getItems().setAll(IngredientMeasuringUnits.values());
    }



}
