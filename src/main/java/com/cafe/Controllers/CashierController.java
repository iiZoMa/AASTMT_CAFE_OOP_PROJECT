package com.cafe.Controllers;

import com.cafe.Classes.OrderItems;
import com.cafe.Classes.OrderStatus;
import com.cafe.Classes.Orders;
import com.cafe.Repositories.OrderRepository;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.stream.Collectors;

public class CashierController extends PrimaryController {
    @FXML
    private Label nameLabel;

    @FXML
    private Label userInitialLabel;

    @FXML
    private Label userShortNameLabel;

    @FXML
    private ListView<Orders> ordersListView;

    @FXML
    private ListView<Orders> doneOrdersListView;

    private final ObservableList<Orders> activeOrders = FXCollections.observableArrayList();
    private final ObservableList<Orders> doneOrders = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (AppData.currentuser != null) {
            displayName(AppData.currentuser.getFirstName());
        }
        if (ordersListView != null) {
            ordersListView.setItems(activeOrders);
            ordersListView.setPlaceholder(new Label("No active customer orders."));
            ordersListView.setCellFactory(listView -> new OrderCell());
        }
        if (doneOrdersListView != null) {
            doneOrdersListView.setItems(doneOrders);
            doneOrdersListView.setPlaceholder(new Label("No done orders yet."));
            doneOrdersListView.setCellFactory(listView -> new OrderCell());
        }
        reloadOrdersQuietly();
        syncOrderLists();
        AppData.orders.addListener((ListChangeListener<Orders>) change -> syncOrderLists());
    }

    private void reloadOrdersQuietly() {
        OrderRepository orderRepository = null;
        try {
            orderRepository = new OrderRepository();
            AppData.orders.setAll(orderRepository.getAllOrders());
        } catch (SQLException ignored) {
            // Keep existing in-memory orders if refresh fails on init
        } finally {
            if (orderRepository != null) {
                orderRepository.close();
            }
        }
    }

    private void syncOrderLists() {
        activeOrders.setAll(AppData.orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.COMPLETED)
                .collect(Collectors.toList()));
        doneOrders.setAll(AppData.orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList()));
    }

    @FXML
    public void refreshOrders(ActionEvent e) {
        OrderRepository orderRepository = null;
        try {
            orderRepository = new OrderRepository();
            AppData.orders.setAll(orderRepository.getAllOrders());
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Failed to load orders: " + ex.getMessage()).showAndWait();
        } finally {
            if (orderRepository != null) {
                orderRepository.close();
            }
        }
        syncOrderLists();
    }

    private void updateOrderStatus(Orders order, OrderStatus newStatus) {
        OrderRepository orderRepository = null;
        try {
            orderRepository = new OrderRepository();
            orderRepository.updateOrderStatus(order.getOrderid(), newStatus);
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Failed to update order status: " + ex.getMessage()).showAndWait();
            return;
        } finally {
            if (orderRepository != null) {
                orderRepository.close();
            }
        }
        order.setStatusFromDatabase(newStatus);
        syncOrderLists();
        if (ordersListView != null) ordersListView.refresh();
        if (doneOrdersListView != null) doneOrdersListView.refresh();
    }

    public void displayName(String name) {
        nameLabel.setText("Hello " + name);
        if (name != null && !name.isEmpty()) {
            if (userShortNameLabel != null) userShortNameLabel.setText(name);
            if (userInitialLabel != null) userInitialLabel.setText(name.substring(0, 1).toUpperCase());
        }
    }

    public void signout(ActionEvent e) throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Sign out?");
        alert.setHeaderText("You are about to sign out!");
        alert.setContentText("Are you sure you want to proceed?");

        if (alert.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
            AppData.currentuser = null;
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/accountCreationScene.fxml"));
            switchScene(e, loader);
        }
    }

    public void accessOptions(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierMenuOrders.fxml"));
        switchScene(e, loader);
    }

    private class OrderCell extends ListCell<Orders> {
        private final Label headerLabel = new Label();
        private final Label statusBadge = new Label();
        private final Label itemsLabel = new Label();
        private final Label totalLabel = new Label();
        private final Button pendingBtn = new Button("Pending");
        private final Button doneBtn = new Button("Done");
        private final Button cancelBtn = new Button("Cancelled");
        private final VBox card = new VBox(6);

        private OrderCell() {
            headerLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #231812;");
            itemsLabel.setWrapText(true);
            itemsLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7D6D63;");
            totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #231812;");

            pendingBtn.setCursor(Cursor.HAND);
            doneBtn.setCursor(Cursor.HAND);
            cancelBtn.setCursor(Cursor.HAND);

            pendingBtn.setOnAction(e -> {
                Orders order = getItem();
                if (order != null) updateOrderStatus(order, OrderStatus.PENDING);
            });
            doneBtn.setOnAction(e -> {
                Orders order = getItem();
                if (order != null) updateOrderStatus(order, OrderStatus.COMPLETED);
            });
            cancelBtn.setOnAction(e -> {
                Orders order = getItem();
                if (order != null) updateOrderStatus(order, OrderStatus.CANCELLED);
            });

            Region topSpacer = new Region();
            HBox.setHgrow(topSpacer, Priority.ALWAYS);
            HBox topRow = new HBox(6, headerLabel, topSpacer, statusBadge);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Region bottomSpacer = new Region();
            HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
            HBox bottomRow = new HBox(6, pendingBtn, doneBtn, cancelBtn, bottomSpacer, totalLabel);
            bottomRow.setAlignment(Pos.CENTER_LEFT);

            card.setPadding(new Insets(10));
            card.setStyle("-fx-background-color: #FAF5F0; -fx-background-radius: 10; -fx-border-color: #EAE1D7; -fx-border-radius: 10;");
            card.getChildren().addAll(topRow, itemsLabel, bottomRow);
        }

        @Override
        protected void updateItem(Orders order, boolean empty) {
            super.updateItem(order, empty);
            if (empty || order == null) {
                setGraphic(null);
                setStyle("-fx-background-color: transparent;");
                return;
            }

            String customerName = order.getCustomer() != null
                    ? order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName()
                    : "Walk-in";
            headerLabel.setText("Order #" + order.getOrderid() + " - " + customerName + " (" + order.getMethod().name() + ")");
            applyStatusUI(order.getStatus());

            String itemsSummary = order.getItems().stream()
                    .map(OrderCell::formatOrderItem)
                    .collect(Collectors.joining(", "));
            itemsLabel.setText(itemsSummary.isEmpty() ? "No items" : itemsSummary);
            totalLabel.setText(String.format("%.2f EGP", order.calculateTotal()));

            setStyle("-fx-background-color: transparent; -fx-padding: 3 0 3 0;");
            setGraphic(card);
        }

        private void applyStatusUI(OrderStatus status) {
            String inactive = "-fx-background-color: #FFFFFF; -fx-text-fill: #7D6D63; -fx-border-color: #E6DDD3; -fx-border-radius: 6; -fx-background-radius: 6; -fx-font-size: 10px; -fx-padding: 3 9 3 9;";
            pendingBtn.setStyle(status == OrderStatus.PENDING
                    ? "-fx-background-color: #D97706; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 6; -fx-font-size: 10px; -fx-padding: 3 9 3 9;"
                    : inactive);
            doneBtn.setStyle(status == OrderStatus.COMPLETED
                    ? "-fx-background-color: #8B3A22; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 6; -fx-font-size: 10px; -fx-padding: 3 9 3 9;"
                    : inactive);
            cancelBtn.setStyle(status == OrderStatus.CANCELLED
                    ? "-fx-background-color: #B42318; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 6; -fx-font-size: 10px; -fx-padding: 3 9 3 9;"
                    : inactive);

            if (status == OrderStatus.COMPLETED) {
                statusBadge.setText("DONE");
                statusBadge.setStyle("-fx-background-color: #E6F4EC; -fx-text-fill: #1D6F42; -fx-font-weight: bold; -fx-font-size: 10px; -fx-background-radius: 999; -fx-padding: 2 9 2 9;");
                card.setStyle("-fx-background-color: #FAF5F0; -fx-background-radius: 10; -fx-border-color: #EAE1D7; -fx-border-radius: 10;");
            } else if (status == OrderStatus.CANCELLED) {
                statusBadge.setText("CANCELLED");
                statusBadge.setStyle("-fx-background-color: #FDECEC; -fx-text-fill: #B42318; -fx-font-weight: bold; -fx-font-size: 10px; -fx-background-radius: 999; -fx-padding: 2 9 2 9;");
                card.setStyle("-fx-background-color: #FFF7F7; -fx-background-radius: 10; -fx-border-color: #F5C2C2; -fx-border-radius: 10;");
            } else if (status == OrderStatus.PENDING) {
                statusBadge.setText("PENDING");
                statusBadge.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #92400E; -fx-font-weight: bold; -fx-font-size: 10px; -fx-background-radius: 999; -fx-padding: 2 9 2 9;");
                card.setStyle("-fx-background-color: #FAF5F0; -fx-background-radius: 10; -fx-border-color: #EAE1D7; -fx-border-radius: 10;");
            } else {
                statusBadge.setText(status.name());
                statusBadge.setStyle("-fx-background-color: #F4ECE4; -fx-text-fill: #8B3A22; -fx-font-weight: bold; -fx-font-size: 10px; -fx-background-radius: 999; -fx-padding: 2 9 2 9;");
                card.setStyle("-fx-background-color: #FAF5F0; -fx-background-radius: 10; -fx-border-color: #EAE1D7; -fx-border-radius: 10;");
            }
        }

        private static String formatOrderItem(OrderItems item) {
            String productName = item.getProduct() != null ? item.getProduct().getName() : "Item";
            return item.getQuantity() + "x " + productName;
        }
    }
}
