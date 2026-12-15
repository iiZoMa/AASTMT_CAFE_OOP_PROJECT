package com.cafe.Controllers;

import com.cafe.Classes.IngredientMeasuringUnits;
import com.cafe.Classes.IngredientType;
import com.cafe.Classes.Ingredients;
import com.cafe.Repositories.IngredientRepository;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import com.cafe.Cells.inventoryItemCell;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

public class InventoryController extends PrimaryController{
    //ingredient creation
    @FXML
    private ListView<Ingredients> inventoryListView;
    @FXML
    private ChoiceBox<IngredientType> foodType,editFoodType;
    @FXML
    private  ChoiceBox<IngredientMeasuringUnits> measuringUnitChoice,editMeasuringUnitChoice;
    @FXML
    private Spinner<Double> maxThreshold,lowThreshold,editMaxThreshold,editLowThreshold;
    @FXML
    private TextField ingredientCreateName,editIngredientName;
    @FXML
    private Label errorLabel,errorLabel1;
    @FXML
    private AnchorPane addIngredientPopup,editItemPopup;

    SpinnerValueFactory<Double> maxValue = new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0,1000.0,0.0);
    SpinnerValueFactory<Double> minValue = new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0,1000.0,0);
    SpinnerValueFactory<Double> editMaxValue = new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0,1000.0,0.0);
    SpinnerValueFactory<Double> editMinValue = new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0,1000.0,0);
    @FXML
    public void initialize(){
        inventoryListView.setItems(AppData.ingredients);
        inventoryListView.setCellFactory(listView -> new inventoryItemCell(this));
        foodType.getItems().setAll(IngredientType.values());
        editFoodType.getItems().setAll(IngredientType.values());
        measuringUnitChoice.getItems().setAll(IngredientMeasuringUnits.values());
        editMeasuringUnitChoice.getItems().setAll(IngredientMeasuringUnits.values());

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
                //AppData.ingredients.add(new Ingredients(ingredientCreateName.getText(),new BigDecimal(lowThreshold.getValue())  ,new BigDecimal(maxThreshold.getValue()),foodType.getValue(),measuringUnitChoice.getValue(),new BigDecimal(editCurrentWeight.getValue()),response.getValue()));
                Ingredients ingredient = new Ingredients(
                        ingredientCreateName.getText(),
                        lowThreshold.getValue(),
                        maxThreshold.getValue(),
                        foodType.getValue(),
                        measuringUnitChoice.getValue(),
                        0.0,
                        true
                );

                IngredientRepository ingredientRepository = null;
                try {
                    ingredientRepository = new IngredientRepository();
                    ingredientRepository.addIngredient(ingredient);
                    AppData.ingredients.add(ingredient);

                    resetForm(e);
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                } finally {
                    if (ingredientRepository != null) {
                        ingredientRepository.close();
                    }
                }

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
        editItemPopup.setVisible(false);
        foodType.setDisable(true);
        measuringUnitChoice.setDisable(true);
        maxThreshold.setDisable(true);
        lowThreshold.setDisable(true);
        errorLabel.setVisible(false);
    }
    private Ingredients current;
    public void editItemButton(ActionEvent e,Ingredients ingredient){
        current = ingredient;
        editItemPopup.setVisible(true);
        editIngredientName.setText(ingredient.getName());
        editFoodType.setValue(ingredient.getType());
        editMaxValue.setValue(ingredient.getMaxThresHold());
        editMaxThreshold.setValueFactory(editMaxValue);
        editMinValue.setValue(ingredient.getLowThresHold());
        editLowThreshold.setValueFactory(editMinValue);
        editMeasuringUnitChoice.setValue(ingredient.getUnit());

    }

    public void updateItem(ActionEvent e){
            if(maxValue!=null && minValue!=null && editIngredientName.getText()!= ""){
                current.setLowThresHold(editLowThreshold.getValue());
                current.setMaxThresHold(editMaxThreshold.getValue());
                current.setName(editIngredientName.getText());
                current.setType(editFoodType.getValue());
                current.setUnit(editMeasuringUnitChoice.getValue());
                inventoryListView.refresh();
                resetForm(e);
            }else{
                giveError("*All information is required.nothing can be left empty",errorLabel);
            }

        }

        public void deleteIngredient(ActionEvent e,Ingredients ingredient){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Ingredient removal");
        alert.setHeaderText("You are about to delete " + ingredient.getName());
        alert.setContentText("Proceed removal?");
        if(alert.showAndWait().get() == ButtonType.OK){
            AppData.ingredients.remove(ingredient);
            inventoryListView.refresh();
        }
        }

        public void backout(ActionEvent e) throws IOException {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/adminDashboard.fxml"));
            switchScene(e,loader);
        }
    }


