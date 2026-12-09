package com.cafe.Controllers;

import com.cafe.Classes.IngredientMeasuringUnits;
import com.cafe.Classes.IngredientType;
import com.cafe.Classes.Ingredients;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.cafe.Cells.inventoryItemCell;
import javafx.scene.layout.AnchorPane;

public class InventoryController extends PrimaryController{

    @FXML
    private ListView<Ingredients> inventoryListView;
    @FXML
    private ChoiceBox<IngredientType> foodType;
    @FXML
    private  ChoiceBox<IngredientMeasuringUnits> measuringUnitChoice;
    @FXML
    private Spinner<Double> maxThreshold;
    @FXML
    private Spinner<Double> lowThreshold;
    @FXML
    private TextField ingredientCreateName;
    @FXML
    private Label errorLabel;
    @FXML
    private AnchorPane addIngredientPopup;

    SpinnerValueFactory<Double> maxValue = new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0,1000.0,0.0);
    SpinnerValueFactory<Double> minValue = new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0,1000.0,0);
    @FXML
    public void initialize(){
        inventoryListView.setItems(AppData.ingredients);
        inventoryListView.setCellFactory(listView -> new inventoryItemCell());
        foodType.getItems().setAll(IngredientType.values());
        measuringUnitChoice.getItems().setAll(IngredientMeasuringUnits.values());

        maxThreshold.setValueFactory(maxValue);

        lowThreshold.setValueFactory(minValue);

        ingredientCreateName.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                if(ingredientCreateName.getText() != ""){
                    foodType.setDisable(false);
                    foodType.valueProperty().addListener(new ChangeListener<IngredientType>() {
                        @Override
                        public void changed(ObservableValue<? extends IngredientType> observable, IngredientType oldValue, IngredientType newValue) {
                            if(foodType.getValue()!=null){
                                measuringUnitChoice.setDisable(false);
                                measuringUnitChoice.valueProperty().addListener(new ChangeListener<IngredientMeasuringUnits>() {
                                    @Override
                                    public void changed(ObservableValue<? extends IngredientMeasuringUnits> observable, IngredientMeasuringUnits oldValue, IngredientMeasuringUnits newValue) {
                                        if(measuringUnitChoice.getValue() != null){
                                            maxThreshold.setDisable(false);
                                            lowThreshold.setDisable(false);
                                        }
                                    }
                                });
                            }
                        }
                    });
                }
            }
        });
    }


    public void addIngredient(ActionEvent e){
        if(Ingredients.checkExistingingredient(ingredientCreateName.getText())){
            if(measuringUnitChoice != null && foodType.getValue() != null && maxValue!=null && minValue!=null){
                AppData.ingredients.add(new Ingredients(ingredientCreateName.getText(),lowThreshold.getValue(),maxThreshold.getValue(),foodType.getValue(),measuringUnitChoice.getValue()));
                resetForm(e);
            }else{
                giveError("*All information is required.nothing can be left empty",errorLabel);
            }

        }else{
            giveError("*there is already an existing ingriedient",errorLabel);
        }

    }

    public void addIngredientButton(ActionEvent e){
        addIngredientPopup.setVisible(true);
    }
    public void resetForm(ActionEvent e){
        ingredientCreateName.setText("");
        foodType.setValue(null);
        measuringUnitChoice.setValue(null);
        maxValue.setValue(0.0);
        minValue.setValue(0.0);
        addIngredientPopup.setVisible(false);
        foodType.setDisable(true);
        measuringUnitChoice.setDisable(true);
        maxThreshold.setDisable(true);
        lowThreshold.setDisable(true);
    }

}
