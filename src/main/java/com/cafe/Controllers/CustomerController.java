package com.cafe.Controllers;

import com.cafe.Classes.OrderItems;
import com.cafe.Classes.OrderStatus;
import com.cafe.Classes.Orders;
import com.cafe.Classes.Products;
import com.cafe.Repositories.OrderRepository;
import com.cafe.Users.Customer;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.stream.Collectors;

public class CustomerController extends PrimaryController {
    @FXML
    private Label nameLabel;
    @FXML
    private Button signoutButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button railHomeBtn;
    @FXML
    private Button railOrdersBtn;
    @FXML
    private Label userInitialLabel;
    @FXML
    private Label userShortNameLabel;
    @FXML
    private HBox featuredProducts;
    @FXML
    private VBox homePane;
    @FXML
    private VBox historyPane;
    @FXML
    private ListView<Orders> customerOrdersListView;

    private final ObservableList<Orders> myOrders = FXCollections.observableArrayList();
    private boolean showingHistory = false;

    private static final String RAIL_ACTIVE =
            "-fx-background-color: #F4ECE4; -fx-text-fill: #8B3A22; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 4 10 4;";
    private static final String RAIL_INACTIVE =
            "-fx-background-color: transparent; -fx-text-fill: #7D6D63; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 10 4 10 4;";

    @FXML
    public void initialize() {
        if (AppData.currentuser != null) {
            displayName(AppData.currentuser.getFirstName());
        }
        showFeaturedProducts();

        if (customerOrdersListView != null) {
            customerOrdersListView.setItems(myOrders);
            customerOrdersListView.setPlaceholder(new Label("You have not placed any orders yet."));
            customerOrdersListView.setCellFactory(listView -> new CustomerOrderCell());
            syncCustomerOrders();
            AppData.orders.addListener((ListChangeListener<Orders>) change -> syncCustomerOrders());
        }
    }

    public void displayName(String name) {
        nameLabel.setText("Hello " + name);
        if (name != null && !name.isEmpty()) {
            if (userShortNameLabel != null) userShortNameLabel.setText(name);
            if (userInitialLabel != null) userInitialLabel.setText(name.substring(0, 1).toUpperCase());
        }
    }

    @FXML
    public void showHome(ActionEvent event) {
        setHistoryVisible(false);
    }

    @FXML
    public void showHistory(ActionEvent event) {
        setHistoryVisible(true);
    }

    @FXML
    public void toggleHistory(ActionEvent event) {
        setHistoryVisible(!showingHistory);
    }

    private void setHistoryVisible(boolean show) {
        showingHistory = show;
        if (homePane != null && historyPane != null) {
            homePane.setVisible(!showingHistory);
            homePane.setManaged(!showingHistory);
            historyPane.setVisible(showingHistory);
            historyPane.setManaged(showingHistory);
        }
        if (historyButton != null) {
            historyButton.setText(showingHistory ? "HOME" : "HISTORY");
            historyButton.setStyle(showingHistory
                    ? "-fx-background-color: #231812; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 6 16 6 16;"
                    : "-fx-background-color: #F5EFE8; -fx-text-fill: #231812; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 6 16 6 16;");
        }
        if (railHomeBtn != null && railOrdersBtn != null) {
            railHomeBtn.setStyle(showingHistory ? RAIL_INACTIVE : RAIL_ACTIVE);
            railOrdersBtn.setStyle(showingHistory ? RAIL_ACTIVE : RAIL_INACTIVE);
        }
        if (showingHistory) {
            refreshOrders(null);
        }
    }

    @FXML
    public void refreshOrders(ActionEvent event) {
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
        syncCustomerOrders();
    }

    private void cancelOrder(Orders order) {
        if (order == null || order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancel Order");
        confirm.setHeaderText("Cancel Order #" + order.getOrderid() + "?");
        confirm.setContentText("Are you sure you want to cancel this order?");
        if (!confirm.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
            return;
        }

        OrderRepository orderRepository = null;
        try {
            orderRepository = new OrderRepository();
            orderRepository.updateOrderStatus(order.getOrderid(), OrderStatus.CANCELLED);
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Failed to cancel order: " + ex.getMessage()).showAndWait();
            return;
        } finally {
            if (orderRepository != null) {
                orderRepository.close();
            }
        }

        order.setStatusFromDatabase(OrderStatus.CANCELLED);
        if (customerOrdersListView != null) {
            customerOrdersListView.refresh();
        }
    }

    private void syncCustomerOrders() {
        if (!(AppData.currentuser instanceof Customer)) {
            myOrders.clear();
            return;
        }
        int customerId = AppData.currentuser.getUserId();
        myOrders.setAll(AppData.orders.stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getUserId() == customerId)
                .collect(Collectors.toList()));
    }

    private void showFeaturedProducts() {
        featuredProducts.getChildren().clear();
        int shown = 0;
        for (Products product : AppData.products) {
            if (!product.isAvailable()) {
                continue;
            }
            featuredProducts.getChildren().add(createFeaturedCard(product, shown == 0));
            if (++shown == 3) {
                break;
            }
        }
        if (shown == 0) {
            Label emptyMessage = new Label("No products are available right now.");
            emptyMessage.setStyle("-fx-text-fill: #7D6D63;");
            featuredProducts.getChildren().add(emptyMessage);
        }
    }

    private VBox createFeaturedCard(Products product, boolean topPick) {
        ImageView image = new ImageView();
        image.setFitWidth(148);
        image.setFitHeight(82);
        image.setPreserveRatio(true);

        String imagePath = product.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                File file = new File(imagePath);
                if (file.exists()) {
                    image.setImage(new Image(file.toURI().toString()));
                } else if (getClass().getResource(imagePath) != null) {
                    image.setImage(new Image(getClass().getResource(imagePath).toExternalForm()));
                }
            } catch (RuntimeException ignored) {
                image.setImage(null);
            }
        }

        StackPane imageWrapper = new StackPane(image);
        imageWrapper.setPrefSize(166, 94);
        imageWrapper.setStyle("-fx-background-color: #F7F1EB; -fx-background-radius: 10;");
        if (topPick) {
            Label badge = new Label("Popular");
            badge.setStyle("-fx-background-color: #231812; -fx-text-fill: #FFFFFF; -fx-font-size: 9px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 2 6 2 6;");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(6));
            imageWrapper.getChildren().add(badge);
        }

        Label name = new Label(product.getName());
        name.setWrapText(true);
        name.setAlignment(Pos.CENTER);
        name.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #231812;");
        Label price = new Label(String.format("%.2f EGP", product.getPrice()));
        price.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #8B3A22;");

        VBox card = new VBox(8, imageWrapper, name, price);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(12));
        card.setPrefSize(190, 178);
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 14; -fx-border-color: #EAE1D7; -fx-border-radius: 14; -fx-effect: dropshadow(gaussian, rgba(55,34,20,0.06), 10, 0, 0, 2);");
        return card;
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
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/CustomerMenu.fxml"));
        switchScene(e, loader);
    }

    private class CustomerOrderCell extends ListCell<Orders> {
        private final Label orderIdLabel = new Label();
        private final Label statusBadge = new Label();
        private final Label itemsLabel = new Label();
        private final Label totalLabel = new Label();
        private final Button cancelButton = new Button("Cancel Order");
        private final VBox card = new VBox(8);

        private CustomerOrderCell() {
            orderIdLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #231812;");
            itemsLabel.setWrapText(true);
            itemsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7D6D63;");
            totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #8B3A22;");

            cancelButton.setCursor(Cursor.HAND);
            cancelButton.setStyle("-fx-background-color: #FDECEC; -fx-text-fill: #B42318; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 5 12 5 12;");
            cancelButton.setOnAction(e -> {
                Orders order = getItem();
                if (order != null) {
                    cancelOrder(order);
                }
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox topRow = new HBox(8, orderIdLabel, spacer, statusBadge);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Region bottomSpacer = new Region();
            HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
            HBox bottomRow = new HBox(8, cancelButton, bottomSpacer, totalLabel);
            bottomRow.setAlignment(Pos.CENTER_LEFT);

            card.setPadding(new Insets(12));
            card.setStyle("-fx-background-color: #FAF5F0; -fx-background-radius: 12; -fx-border-color: #EAE1D7; -fx-border-radius: 12;");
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

            orderIdLabel.setText("Order #" + order.getOrderid());
            OrderStatus status = order.getStatus();
            applyStatusBadge(status);

            boolean canCancel = status != OrderStatus.COMPLETED && status != OrderStatus.CANCELLED;
            cancelButton.setVisible(canCancel);
            cancelButton.setManaged(canCancel);

            card.setStyle(status == OrderStatus.CANCELLED
                    ? "-fx-background-color: #FFF7F7; -fx-background-radius: 12; -fx-border-color: #F5C2C2; -fx-border-radius: 12;"
                    : "-fx-background-color: #FAF5F0; -fx-background-radius: 12; -fx-border-color: #EAE1D7; -fx-border-radius: 12;");

            String itemsSummary = order.getItems().stream()
                    .map(CustomerOrderCell::formatOrderItem)
                    .collect(Collectors.joining(", "));
            itemsLabel.setText(itemsSummary.isEmpty() ? "No items" : itemsSummary);
            totalLabel.setText(String.format("Total: %.2f EGP", order.calculateTotal()));

            setStyle("-fx-background-color: transparent; -fx-padding: 4 0 4 0;");
            setGraphic(card);
        }

        private void applyStatusBadge(OrderStatus status) {
            String label;
            String style;
            if (status == OrderStatus.COMPLETED) {
                label = "DONE";
                style = "-fx-background-color: #E6F4EC; -fx-text-fill: #1D6F42; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 999; -fx-padding: 3 11 3 11;";
            } else if (status == OrderStatus.CANCELLED) {
                label = "CANCELLED";
                style = "-fx-background-color: #FDECEC; -fx-text-fill: #B42318; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 999; -fx-padding: 3 11 3 11;";
            } else if (status == OrderStatus.PENDING) {
                label = "PENDING";
                style = "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 999; -fx-padding: 3 11 3 11;";
            } else {
                label = status.name();
                style = "-fx-background-color: #F4ECE4; -fx-text-fill: #8B3A22; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 999; -fx-padding: 3 11 3 11;";
            }
            statusBadge.setText(label);
            statusBadge.setStyle(style);
        }

        private static String formatOrderItem(OrderItems item) {
            String name = item.getProduct() != null ? item.getProduct().getName() : "Item";
            return item.getQuantity() + "x " + name;
        }
    }
}
