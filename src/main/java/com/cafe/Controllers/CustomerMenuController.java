package com.cafe.Controllers;

import com.cafe.Classes.CartItem;
import com.cafe.Classes.OrderMethod;
import com.cafe.Classes.Orders;
import com.cafe.Classes.Products;
import com.cafe.Classes.foodCategory;
import com.cafe.Repositories.OrderRepository;
import com.cafe.Users.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class CustomerMenuController extends PrimaryController {
    @FXML private HBox categoryButtonContainer;
    @FXML private Label selectedCategoryLabel;
    @FXML private GridPane itemsGrid;
    @FXML private ListView<CartItem> orderListView;
    @FXML private Label totalLabel;
    @FXML private Label subtotalLabel;
    @FXML private Button placeOrderBtn;
    @FXML private TextField searchField;
    @FXML private Label userInitialLabel;
    @FXML private Label userShortNameLabel;

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final Map<foodCategory, Button> categoryButtons = new LinkedHashMap<>();
    private Button allCategoryButton;
    private foodCategory selectedCategory = null; // null means All

    private static final String ACTIVE_CAT_STYLE =
            "-fx-background-color: #8B3A22; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 999; -fx-border-radius: 999; -fx-padding: 6 16 6 16;";
    private static final String INACTIVE_CAT_STYLE =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #231812; -fx-font-size: 12px; -fx-border-color: #E6DDD3; -fx-border-radius: 999; -fx-background-radius: 999; -fx-padding: 6 16 6 16;";

    @FXML
    public void initialize() {
        if (AppData.currentuser != null && AppData.currentuser.getFirstName() != null && !AppData.currentuser.getFirstName().isEmpty()) {
            String first = AppData.currentuser.getFirstName();
            if (userShortNameLabel != null) userShortNameLabel.setText(first);
            if (userInitialLabel != null) userInitialLabel.setText(first.substring(0, 1).toUpperCase());
        }

        orderListView.setItems(cartItems);
        orderListView.setPlaceholder(new Label("Your cart is empty"));
        orderListView.setCellFactory(listView -> new CartItemCell());

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> renderProductGrid());
        }

        generateCategoryButtons();
        selectCategory(null);
        updateTotals();
    }

    private void generateCategoryButtons() {
        categoryButtonContainer.getChildren().clear();
        categoryButtons.clear();

        allCategoryButton = new Button("All");
        allCategoryButton.setPrefHeight(32);
        allCategoryButton.setCursor(Cursor.HAND);
        allCategoryButton.setStyle(ACTIVE_CAT_STYLE);
        allCategoryButton.setOnAction(event -> selectCategory(null));
        categoryButtonContainer.getChildren().add(allCategoryButton);

        for (foodCategory category : foodCategory.values()) {
            if (!hasAvailableProducts(category)) {
                continue;
            }

            Button button = new Button(category.toString());
            button.setPrefHeight(32);
            button.setCursor(Cursor.HAND);
            button.setStyle(INACTIVE_CAT_STYLE);
            button.setOnAction(event -> selectCategory(category));
            categoryButtons.put(category, button);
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
        selectedCategoryLabel.setText(category == null ? "All Items" : category.toString());
        if (allCategoryButton != null) {
            allCategoryButton.setStyle(category == null ? ACTIVE_CAT_STYLE : INACTIVE_CAT_STYLE);
        }
        for (Map.Entry<foodCategory, Button> entry : categoryButtons.entrySet()) {
            entry.getValue().setStyle(entry.getKey() == category ? ACTIVE_CAT_STYLE : INACTIVE_CAT_STYLE);
        }
        renderProductGrid();
    }

    private void renderProductGrid() {
        itemsGrid.getChildren().clear();
        String query = searchField != null && searchField.getText() != null
                ? searchField.getText().trim().toLowerCase()
                : "";

        int index = 0;
        for (Products product : AppData.products) {
            if (!product.isAvailable()) {
                continue;
            }
            if (selectedCategory != null && product.getCategory() != selectedCategory) {
                continue;
            }
            if (!query.isEmpty()) {
                String nameMatch = product.getName() != null ? product.getName().toLowerCase() : "";
                String descMatch = product.getDescription() != null ? product.getDescription().toLowerCase() : "";
                if (!nameMatch.contains(query) && !descMatch.contains(query)) {
                    continue;
                }
            }
            int row = index / 3;
            int column = index % 3;
            itemsGrid.add(createProductFrame(product, index == 0), column, row);
            index++;
        }
    }

    private VBox createProductFrame(Products product, boolean featured) {
        ImageView image = new ImageView();
        image.setFitHeight(92);
        image.setFitWidth(160);
        image.setPreserveRatio(true);
        loadImage(image, product);

        StackPane imageWrapper = new StackPane(image);
        imageWrapper.setPrefSize(172, 102);
        imageWrapper.setStyle("-fx-background-color: #F7F1EB; -fx-background-radius: 10;");
        if (featured) {
            Label badge = new Label("Popular");
            badge.setStyle("-fx-background-color: #231812; -fx-text-fill: #FFFFFF; -fx-font-size: 9px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 2 6 2 6;");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(6));
            imageWrapper.getChildren().add(badge);
        }

        Label name = new Label(product.getName());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #231812;");

        String descText = (product.getDescription() != null && !product.getDescription().isBlank())
                ? product.getDescription()
                : (product.getCategory() != null ? product.getCategory().toString() : "Freshly prepared");
        Label subtitle = new Label(descText);
        subtitle.setWrapText(true);
        subtitle.setMaxHeight(28);
        subtitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #7D6D63;");

        Label price = new Label(String.format("%.2f EGP", product.getPrice()));
        price.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #231812;");

        Button add = new Button("+");
        add.setMinSize(30, 30);
        add.setPrefSize(30, 30);
        add.setCursor(Cursor.HAND);
        add.setStyle("-fx-background-color: #8B3A22; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 0;");
        add.setOnAction(event -> addToOrder(product));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bottomRow = new HBox(8, price, spacer, add);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Region vSpacer = new Region();
        VBox.setVgrow(vSpacer, Priority.ALWAYS);

        VBox frame = new VBox(6, imageWrapper, name, subtitle, vSpacer, bottomRow);
        frame.setPadding(new Insets(10));
        frame.setPrefSize(192, 224);
        frame.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 14; -fx-border-color: #EAE1D7; -fx-border-radius: 14; -fx-effect: dropshadow(gaussian, rgba(55,34,20,0.05), 8, 0, 0, 2);");
        return frame;
    }

    private void loadImage(ImageView imageView, Products product) {
        String imagePath = product.getImagePath();
        if (imagePath == null || imagePath.isEmpty()) {
            return;
        }
        try {
            File file = new File(imagePath);
            if (file.exists()) {
                imageView.setImage(new Image(file.toURI().toString()));
            } else if (getClass().getResource(imagePath) != null) {
                imageView.setImage(new Image(getClass().getResource(imagePath).toExternalForm()));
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
        String formatted = String.format("%.2f EGP", total);
        totalLabel.setText(formatted);
        if (subtotalLabel != null) {
            subtotalLabel.setText(formatted);
        }
        if (placeOrderBtn != null) {
            placeOrderBtn.setText("Place Order • " + formatted);
        }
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

        OrderRepository orderRepository = null;
        try {
            orderRepository = new OrderRepository();
            orderRepository.addOrder(order);
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Failed to save order to database: " + ex.getMessage()).showAndWait();
            return;
        } finally {
            if (orderRepository != null) {
                orderRepository.close();
            }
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
        private final Label unitPrice = new Label();
        private final Label quantity = new Label();
        private final Label total = new Label();
        private final VBox root = new VBox(6);

        private CartItemCell() {
            name.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #231812;");
            unitPrice.setStyle("-fx-font-size: 10px; -fx-text-fill: #7D6D63;");
            quantity.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #231812;");
            total.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #8B3A22;");

            Button minus = new Button("-");
            Button plus = new Button("+");
            Button remove = new Button("×");

            String qtyBtnStyle = "-fx-background-color: #FFFFFF; -fx-text-fill: #231812; -fx-border-color: #E6DDD3; -fx-border-radius: 6; -fx-font-weight: bold; -fx-background-radius: 6; -fx-min-width: 24; -fx-min-height: 24; -fx-padding: 1 6 1 6;";
            minus.setStyle(qtyBtnStyle);
            plus.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #8B3A22; -fx-border-color: #E6DDD3; -fx-border-radius: 6; -fx-font-weight: bold; -fx-background-radius: 6; -fx-min-width: 24; -fx-min-height: 24; -fx-padding: 1 6 1 6;");
            remove.setStyle("-fx-background-color: #FDECEC; -fx-text-fill: #B42318; -fx-font-weight: bold; -fx-background-radius: 6; -fx-min-width: 24; -fx-min-height: 24; -fx-padding: 1 6 1 6;");
            minus.setCursor(Cursor.HAND);
            plus.setCursor(Cursor.HAND);
            remove.setCursor(Cursor.HAND);

            HBox controls = new HBox(6);
            controls.setAlignment(Pos.CENTER_LEFT);
            Region controlsRegion = new Region();
            HBox.setHgrow(controlsRegion, Priority.ALWAYS);
            controls.getChildren().addAll(minus, quantity, plus, controlsRegion, total, remove);

            VBox nameBox = new VBox(2, name, unitPrice);
            root.setPadding(new Insets(10));
            root.setStyle("-fx-background-color: #FAF5F0; -fx-background-radius: 10; -fx-border-color: #EDE3D9; -fx-border-radius: 10;");
            root.getChildren().addAll(nameBox, controls);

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
                setStyle("-fx-background-color: transparent;");
                return;
            }
            name.setText(item.getProducts().getName());
            unitPrice.setText(String.format("%.2f EGP each", item.getProducts().getPrice()));
            quantity.setText(String.valueOf(item.getQuantity()));
            total.setText(String.format("%.2f EGP", item.getTotalPrice()));
            setStyle("-fx-background-color: transparent; -fx-padding: 3 0 3 0;");
            setGraphic(root);
        }
    }
}
