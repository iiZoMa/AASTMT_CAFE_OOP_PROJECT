package com.cafe.Controllers;

import com.cafe.Cells.CashierOrderCellController;
import com.cafe.Cells.cashierMenuItemCellController;
import com.cafe.Classes.CartItem;
import com.cafe.Classes.OrderMethod;
import com.cafe.Classes.Orders;
import com.cafe.Classes.Products;
import com.cafe.Classes.foodCategory;
import com.cafe.Repositories.OrderRepository;
import com.cafe.Users.Cashier;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CashierMenuOrderController extends PrimaryController {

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
    private foodCategory selectedCategory = null;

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
        orderListView.setPlaceholder(new Label("No items in current order"));
        orderListView.setCellFactory(e -> {
            try {
                return new CashierOrderCellController(this);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                try {
                    loadItemsForCategory(selectedCategory);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
        }

        generateCategoryButtons();
        try {
            selectedCategory(null);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        updateTotals();
    }

    private void generateCategoryButtons() {
        categoryButtonContainer.getChildren().clear();
        categoryButtons.clear();

        allCategoryButton = new Button("All");
        allCategoryButton.setPrefHeight(32);
        allCategoryButton.setCursor(Cursor.HAND);
        allCategoryButton.setStyle(ACTIVE_CAT_STYLE);
        allCategoryButton.setOnAction(e -> {
            try {
                selectedCategory(null);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        categoryButtonContainer.getChildren().add(allCategoryButton);

        for (foodCategory category : foodCategory.values()) {
            Button categoryButton = new Button(category.toString());
            categoryButton.setPrefHeight(32);
            categoryButton.setCursor(Cursor.HAND);
            categoryButton.setStyle(INACTIVE_CAT_STYLE);
            categoryButton.setOnAction(e -> {
                try {
                    selectedCategory(category);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            categoryButtons.put(category, categoryButton);
            categoryButtonContainer.getChildren().add(categoryButton);
        }
    }

    private void selectedCategory(foodCategory currentCategory) throws IOException {
        selectedCategory = currentCategory;
        selectedCategoryLabel.setText(currentCategory == null ? "All Items" : currentCategory.toString());
        if (allCategoryButton != null) {
            allCategoryButton.setStyle(currentCategory == null ? ACTIVE_CAT_STYLE : INACTIVE_CAT_STYLE);
        }
        for (Map.Entry<foodCategory, Button> entry : categoryButtons.entrySet()) {
            entry.getValue().setStyle(entry.getKey() == currentCategory ? ACTIVE_CAT_STYLE : INACTIVE_CAT_STYLE);
        }
        loadItemsForCategory(selectedCategory);
    }

    private void loadItemsForCategory(foodCategory category) throws IOException {
        itemsGrid.getChildren().clear();
        String query = searchField != null && searchField.getText() != null
                ? searchField.getText().trim().toLowerCase()
                : "";

        List<Products> matchingProducts = new ArrayList<>();
        for (Products p : AppData.products) {
            if (category != null && p.getCategory() != category) {
                continue;
            }
            if (!query.isEmpty()) {
                String nameMatch = p.getName() != null ? p.getName().toLowerCase() : "";
                String descMatch = p.getDescription() != null ? p.getDescription().toLowerCase() : "";
                if (!nameMatch.contains(query) && !descMatch.contains(query)) {
                    continue;
                }
            }
            matchingProducts.add(p);
        }

        int columns = 3;
        for (int i = 0; i < matchingProducts.size(); i++) {
            VBox productFrame = createProductFrame(matchingProducts.get(i));
            int row = i / columns;
            int col = i % columns;
            itemsGrid.add(productFrame, col, row);
        }
    }

    private VBox createProductFrame(Products product) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierMenuItemCell.fxml"));
        VBox frame = loader.load();
        cashierMenuItemCellController controller = loader.getController();
        controller.setData(product, this);
        return frame;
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
            placeOrderBtn.setText("Create Order • " + formatted);
        }
    }

    @FXML
    public void clearOrder(ActionEvent e) {
        cartItems.clear();
        updateTotals();
    }

    @FXML
    public void placeOrder(ActionEvent e) {
        if (cartItems.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "The order does not contain items!");
            alert.showAndWait();
            return;
        }
        if (!(AppData.currentuser instanceof Cashier)) {
            new Alert(Alert.AlertType.ERROR, "You must be signed in as a cashier.").showAndWait();
            return;
        }

        Cashier cashier = (Cashier) AppData.currentuser;
        Orders order = new Orders(null, cashier, OrderMethod.CASHIER, "");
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
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Order placed successfully!");
        alert.showAndWait();
        clearOrder(null);
    }

    public void backout(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierDashboard.fxml"));
        switchScene(e, loader);
    }
}
