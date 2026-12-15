package com.cafe.Controllers;

import com.cafe.Classes.CartItem;
import com.cafe.Classes.OrderMethod;
import com.cafe.Classes.Orders;
import com.cafe.Classes.Products;
import com.cafe.Classes.foodCategory;
import com.cafe.Users.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;

public class CustomerMenuController extends PrimaryController {
    @FXML private HBox categoryButtonContainer;
    @FXML private Label selectedCategoryLabel;
    @FXML private GridPane itemsGrid;
    @FXML private ListView<CartItem> orderListView;
    @FXML private Label totalLabel;

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private foodCategory selectedCategory;

    @FXML
    public void initialize() {
        orderListView.setItems(cartItems);
        orderListView.setCellFactory(listView -> new CartItemCell());
        generateCategoryButtons();
        if (foodCategory.values().length > 0) {
            selectCategory(foodCategory.values()[0]);
        }
    }

    private void generateCategoryButtons() {
        categoryButtonContainer.getChildren().clear();
        for (foodCategory category : foodCategory.values()) {
            if (!hasAvailableProducts(category)) {
                continue;
            }

            Button button = new Button(category.toString());
            button.setPrefHeight(30);
            button.setOnAction(event -> selectCategory(category));
            categoryButtonContainer.getChildren().add(button);
        }
    }

    private boolean hasAvailableProducts(foodCategory category) {
        for (Products product : AppData.products) {
            if (product.getCategory() == category && product.isAvailable()) {
                return true;
            }
        }
        return false;
    }

    private void selectCategory(foodCategory category) {
        selectedCategory = category;
        selectedCategoryLabel.setText(category.toString());
        itemsGrid.getChildren().clear();

        int index = 0;
        for (Products product : AppData.products) {
            if (product.getCategory() == category && product.isAvailable()) {
                int row = index / 2;
                int column = index % 2;
                itemsGrid.add(createProductFrame(product), column, row);
                index++;
            }
        }
    }

    private VBox createProductFrame(Products product) {
        ImageView image = new ImageView();
        image.setFitHeight(85);
        image.setFitWidth(150);
        image.setPreserveRatio(true);
        loadImage(image, product);

        Label name = new Label(product.getName());
        name.setWrapText(true);
        Label price = new Label(String.format("%.2f EGP", product.getPrice()));

        Button add = new Button("+ Add");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setOnAction(event -> addToOrder(product));

        VBox frame = new VBox(6, image, name, price, add);
        frame.setAlignment(Pos.CENTER);
        frame.setPadding(new Insets(8));
        frame.setPrefSize(170, 185);
        return frame;
    }

    private void loadImage(ImageView imageView, Products product) {
        if (product.getImagePath() == null || product.getImagePath().isEmpty()) {
            return;
        }
        try {
            File file = new File(product.getImagePath());
            if (file.exists()) {
                imageView.setImage(new Image(file.toURI().toString()));
            } else {
                imageView.setImage(new Image(getClass().getResourceAsStream(product.getImagePath())));
            }
        } catch (RuntimeException ignored) {
            imageView.setImage(null);
        }
    }

    public void addToOrder(Products product) {
        for (CartItem item : cartItems) {
            if (item.getProducts().equals(product)) {
                item.setQuantity(item.getQuantity() + 1);
                orderListView.refresh();
                updateTotals();
                return;
            }
        }
        cartItems.add(new CartItem(product, 1));
        updateTotals();
    }

    public void updateTotals() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            total = total.add(item.getTotalPrice());
        }
        totalLabel.setText(String.format("%.2f EGP", total));
    }

    @FXML
    public void clearOrder(ActionEvent event) {
        cartItems.clear();
        updateTotals();
    }

    @FXML
    public void placeOrder(ActionEvent event) {
        if (cartItems.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "The order does not contain items!").showAndWait();
            return;
        }
        if (!(AppData.currentuser instanceof Customer)) {
            new Alert(Alert.AlertType.ERROR, "You must be signed in as a customer.").showAndWait();
            return;
        }

        Customer customer = (Customer) AppData.currentuser;
        Orders order = new Orders(customer, OrderMethod.MOBILE, "");
        for (CartItem item : cartItems) {
            order.addItem(item.getProducts(), item.getQuantity());
        }
        AppData.orders.add(order);

        new Alert(Alert.AlertType.INFORMATION, "Order placed successfully!").showAndWait();
        clearOrder(event);
    }

    public void backout(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/CustomerDashboard.fxml"));
        switchScene(event, loader);
    }

    private class CartItemCell extends ListCell<CartItem> {
        private final Label name = new Label();
        private final Label quantity = new Label();
        private final Label total = new Label();
        private final VBox root = new VBox(4);

        private CartItemCell() {
            Button minus = new Button("-");
            Button plus = new Button("+");
            Button remove = new Button("X");

            HBox controls = new HBox(6);
            Region controlsRegion = new Region();
            HBox.setHgrow(controlsRegion, Priority.ALWAYS);
            controls.getChildren().addAll(minus, quantity, plus, controlsRegion, remove);

            HBox top = new HBox(6);
            Region topRegion = new Region();
            HBox.setHgrow(topRegion, Priority.ALWAYS);
            top.getChildren().addAll(name, topRegion, total);
            root.getChildren().addAll(top, controls);

            minus.setOnAction(event -> {
                CartItem item = getItem();
                if (item == null) return;
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cartItems.remove(item);
                }
                getListView().refresh();
                updateTotals();
            });
            plus.setOnAction(event -> {
                CartItem item = getItem();
                if (item == null) return;
                item.setQuantity(item.getQuantity() + 1);
                getListView().refresh();
                updateTotals();
            });
            remove.setOnAction(event -> {
                CartItem item = getItem();
                if (item == null) return;
                cartItems.remove(item);
                getListView().refresh();
                updateTotals();
            });
        }

        @Override
        protected void updateItem(CartItem item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            name.setText(item.getProducts().getName());
            quantity.setText(item.getQuantity() + "x");
            total.setText(String.format("%.2f", item.getTotalPrice()));
            setGraphic(root);
        }
    }
}