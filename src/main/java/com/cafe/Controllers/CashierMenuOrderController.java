package com.cafe.Controllers;

import com.cafe.Cells.CashierOrderCellController;
import com.cafe.Cells.cashierMenuItemCellController;
import com.cafe.Classes.CartItem;
import com.cafe.Classes.Orders;
import com.cafe.Classes.Products;
import com.cafe.Classes.foodCategory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CashierMenuOrderController extends PrimaryController{

    @FXML private HBox categoryButtonContainer;
    @FXML
    private Label selectedCategoryLabel;
    @FXML private GridPane itemsGrid;
    @FXML private ListView<CartItem> orderListView;
    @FXML private Label totalLabel;

    private ObservableList<CartItem> cartItems =  FXCollections.observableArrayList();
    private foodCategory selectedCategory;

    @FXML
    public void initialize(){
        orderListView.setItems(cartItems);
        orderListView.setCellFactory(e-> {
            try {
                return new CashierOrderCellController(this);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        generateCategoryButtons();
        if(foodCategory.values().length>0){
            try {
                selectedCategory(foodCategory.values()[0]);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private void generateCategoryButtons(){
        categoryButtonContainer.getChildren().clear();
        foodCategory[] categories = foodCategory.values();
        for(int i =0;i<foodCategory.values().length;i++){
            foodCategory category = categories[i];
            Button categoryButton = new Button(category.toString());
            categoryButton.setPrefHeight(30);

            categoryButton.setOnAction(e-> {
                try {
                    selectedCategory(category);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            categoryButtonContainer.getChildren().add(categoryButton);
        }
    }

    private void selectedCategory(foodCategory currentCategory) throws IOException {
        selectedCategory = currentCategory;
        selectedCategoryLabel.setText(currentCategory.toString());

        loadItemsForCategory(selectedCategory);
    }

    private void loadItemsForCategory(foodCategory category) throws IOException {
        itemsGrid.getChildren().clear();

        List<Products> matchingProducts = new ArrayList<>();
        for(int i = 0;i<AppData.products.size();i++){
            if(AppData.products.get(i).getCategory() == category){
                matchingProducts.add(AppData.products.get(i));

            }
        }
        int columns = 2;
        for(int i = 0;i<matchingProducts.size();i++) {
            VBox productFrame = createProductFrame(matchingProducts.get(i));
            int row = i/columns;
            int col = i % columns;
            itemsGrid.add(productFrame,col,row);
        }
    }

    private VBox createProductFrame(Products product) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierMenuItemCell.fxml"));
        VBox frame = loader.load();
        cashierMenuItemCellController controller = loader.getController();
        controller.setData(product,this);
        return frame;
    }

    public void addToOrder(Products product){
        for(int i=0;i<cartItems.size();i++){
            if(cartItems.get(i).getProducts().equals(product)){
                cartItems.get(i).setQuantity(cartItems.get(i).getQuantity()+1);
                orderListView.refresh();
                updateTotals();
                return;
            }
        }
        cartItems.add(new CartItem(product,1));
        updateTotals();
    }

    public void updateTotals(){
        BigDecimal total = BigDecimal.ZERO;
        for(int i = 0;i<cartItems.size();i++){
            total = total.add(cartItems.get(i).getTotalPrice());
        }
        totalLabel.setText(String.format("%.2f EGP",total));
    }

    @FXML public void clearOrder(ActionEvent e){
        cartItems.clear();
        updateTotals();
    }

    @FXML
    public void placeOrder(ActionEvent e){
        if(cartItems.isEmpty()){
            Alert alert = new Alert(Alert.AlertType.WARNING,"The order does not contain items!");
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Order placed successfully!");
        alert.showAndWait();
        clearOrder(null);
    }

    public void backout(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierDashboard.fxml"));
        switchScene(e,loader);
    }

}
