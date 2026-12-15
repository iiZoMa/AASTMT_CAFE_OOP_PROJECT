package com.cafe.Controllers;

import com.cafe.Cells.menuInventoryCellController;
import com.cafe.Classes.Ingredients;
import com.cafe.Classes.ProductIngredients;
import com.cafe.Classes.Products;
import com.cafe.Classes.foodCategory;
import com.cafe.Repositories.ProductRepository;
import com.cafe.Services.MenuService;
import com.cafe.Users.Admin;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import com.cafe.Controllers.AppData;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.SQLException;

import static com.cafe.Controllers.AppData.products;

public class MenuController extends PrimaryController{
    @FXML private VBox categoriesContainer;

    private String imagePath;
    @FXML private ImageView productImagePreview;

    @FXML private ListView<ProductIngredients> assignedListView;
    @FXML private ListView<Ingredients> inventoryListView;
    @FXML private Label errorLabel,nullErrorLabel;
    @FXML private AnchorPane assignIngredientPopup,addItemPopup;

    @FXML private TextField productName;
    @FXML private TextArea productDesc;
    @FXML private Spinner<Double> productPrice;
    @FXML private ChoiceBox<foodCategory> foodCategoryChoice;

    SpinnerValueFactory<Double> price = new SpinnerValueFactory.DoubleSpinnerValueFactory(1.0,3000.0,1.0);

    private ObservableList<ProductIngredients> assignedIngredients = FXCollections.observableArrayList();
    Admin admin;
    MenuService menuService;

    @FXML public void initialize() throws IOException {
        admin = (Admin) AppData.currentuser;

        try {
            ProductRepository productRepository = new ProductRepository();
            menuService = new MenuService(productRepository);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize MenuController", e);
        }
        products.setAll(menuService.getAllProducts());

        refreshMenuFrames();
        inventoryListView.setItems(AppData.ingredients);
        assignedListView.setItems(assignedIngredients);
        assignedListView.setCellFactory(listView -> new menuInventoryCellController(this));

        inventoryListView.setOnMouseClicked(event -> {
            Ingredients selected = inventoryListView.getSelectionModel().getSelectedItem();
            promptAndAssignIngredient(selected);
            inventoryListView.getSelectionModel().clearSelection();

        });

    productPrice.setValueFactory(price);
    foodCategoryChoice.getItems().setAll(foodCategory.values());
    }
    public void refreshMenuFrames() throws IOException {
        categoriesContainer.getChildren().clear();
        for (foodCategory category : foodCategory.values()) {
            List<Products> matchingProducts = new ArrayList<>();
            for (int i = 0; i< products.size(); i++) {
                if (products.get(i).getCategory() == category) {
                    matchingProducts.add(products.get(i));
                }
            }

            if (matchingProducts.isEmpty()) {
                continue;
            }

            Label categoryTitle = new Label(category.toString());

            HBox row = new HBox(15);
            row.setPadding(new Insets(10));

            for (Products product : matchingProducts) {
                VBox frame = loadProductframe(product);
                row.getChildren().add(frame);
            }

            ScrollPane horizontalScroll = new ScrollPane(row);
            horizontalScroll.setFitToHeight(true);
            horizontalScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            horizontalScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            horizontalScroll.setPrefHeight(235);


            VBox sectionBox = new VBox(8, categoryTitle, horizontalScroll);
            categoriesContainer.getChildren().add(sectionBox);
        }
    }

    private VBox loadProductframe(Products product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/menuItemCell.fxml"));
            VBox frame = loader.load();

            adminMenuItemFrameCellController cardController = loader.getController();
            cardController.setData(product, this);

            return frame;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void addFrame(Products product) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/menuItemCell.fxml"));
        VBox frame = loader.load();
        adminMenuItemFrameCellController controller = loader.getController();
        controller.setData(product,this);
        categoriesContainer.getChildren().add(frame);

    }

    @FXML public void chooseImage(ActionEvent e) throws IOException {
        String path = pickAndSaveImage(e,"Choose an image");
        imagePath = path;
        productImagePreview.setImage(new Image(new File(path).toURI().toString()));
    }

    public void promptAndAssignIngredient(Ingredients selectedIngredient){
        for(int i =0;i<assignedIngredients.size();i++){
            if(assignedIngredients.get(i).getIngredient().equals(selectedIngredient)){
                giveError("ingredient already assigned!",errorLabel);
                return;
            }
        }

        TextInputDialog dialog = new TextInputDialog("1.0");
        dialog.setTitle("Assign Ingredient");
        dialog.setHeaderText("Ingredient: "+selectedIngredient.getName()+"\nMeasuring Unit: "+selectedIngredient.getUnit());
        dialog.setContentText("Enter the subtract amount per order");
        Optional<String> response = dialog.showAndWait();
        response.ifPresent(input->{
            double amount = Double.parseDouble(input.trim());
            if(amount>0){
                assignedIngredients.add(new ProductIngredients(selectedIngredient,amount));
            }else{
                giveError("Subtract amount must be above 0!",errorLabel);
            }
        });
    }

    public void editSubtractAmount(ActionEvent e,ProductIngredients selectedIngredient){
        TextInputDialog dialog = new TextInputDialog(String.valueOf(selectedIngredient.getSubtractAmount()));
        dialog.setTitle("Edit subtract amount");
        dialog.setHeaderText("Ingredient: "+selectedIngredient.getIngredient().getName()+"\nMeasuring Unit: "+selectedIngredient.getIngredient());
        dialog.setContentText("Edit the subtract amount per order");
        Optional<String> response = dialog.showAndWait();
        response.ifPresent(input->{
            double amount = Double.parseDouble(input.trim());
            if(amount>0){
                selectedIngredient.setSubtractAmount(amount);
            }else{
                giveError("Subtract amount must be above 0!",errorLabel);
            }
        });
        assignedListView.refresh();
    }

    public void unassignIngredient(ActionEvent e,ProductIngredients selectedIngredient){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Unassign Ingredient");
        alert.setHeaderText("You are about to remove "+selectedIngredient.getIngredient().getName()+" from this product.");
        alert.setContentText("Proceed?");
        if(alert.showAndWait().get() == ButtonType.OK){
            assignedIngredients.remove(selectedIngredient);
            assignedListView.refresh();
        }
    }

    public void exit(ActionEvent e){
        Node clickedbutton = (Node)e.getSource();
        String buttonId = clickedbutton.getId();
        if("backoutSub".equals(buttonId)){
            assignIngredientPopup.setVisible(false);
        }else if("backoutAdd".equals(buttonId)){
            addItemPopup.setVisible(false);
            resetForm();
        }
        assignIngredientPopup.setVisible(false);
    }

    public void openPopup(ActionEvent e){
        Node clickedbutton = (Node)e.getSource();
        String buttonId = clickedbutton.getId();
        if("openAssign".equals(buttonId)){
            assignIngredientPopup.setVisible(true);
        }else if("openAdd".equals(buttonId)){
            addItemPopup.setVisible(true);
        }
    }

    public void submitProduct(ActionEvent e) throws IOException {
        if(productName.getText()!="" && productDesc.getText() !="" && imagePath!=null &&productPrice.getValue()!=null&&!assignedIngredients.isEmpty()&&foodCategoryChoice.getValue()!=null){
            Products newProduct = new Products(productName.getText(),new BigDecimal(productPrice.getValue()),productDesc.getText(),foodCategoryChoice.getValue(),imagePath);
            newProduct.getIngredientsAssigned().addAll(assignedIngredients);
            menuService.addProduct(admin, newProduct);
            products.add(newProduct);
            refreshMenuFrames();
            resetForm();
        }else{
            giveError("Everything is required!",nullErrorLabel);
        }
    }

    public void resetForm(){
        productName.setText("");
        productDesc.setText("");
        price.setValue(1.0);
        productImagePreview.setImage(new Image(getClass().getResourceAsStream("/images/addImageIcon.png")));
        foodCategoryChoice.setValue(null);
        imagePath = null;
        assignedIngredients.clear();
        assignedListView.refresh();
        addItemPopup.setVisible(false);
        assignIngredientPopup.setVisible(false);
    }
}
