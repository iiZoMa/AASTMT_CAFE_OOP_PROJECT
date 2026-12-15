package com.cafe.Cells;

import com.cafe.Classes.CartItem;
import com.cafe.Controllers.CashierMenuOrderController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;

public class CashierOrderCellController extends ListCell<CartItem> {
    @FXML private Label itemNameLabel;
    @FXML private Label itemTotalLabel;
    @FXML
    private Label quantityLabel;
    @FXML private Button minus;
    @FXML private Button plus;
    @FXML private Button remove;

    private VBox root;
    private CashierMenuOrderController controller;

    public CashierOrderCellController(CashierMenuOrderController controller) throws IOException {
        this.controller = controller;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierOrderCell.fxml"));
        loader.setController(this);
        root = loader.load();

    }

    @Override protected void updateItem(CartItem item,boolean empty){
        super.updateItem(item, empty);
        if(empty||item==null){
            setGraphic(null);
            return;
        }

        itemNameLabel.setText(item.getProducts().getName());
        quantityLabel.setText(String.valueOf(item.getQuantity()));

        BigDecimal lineTotal = item.getProducts().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        itemTotalLabel.setText(String.format("%.2f",lineTotal));

        plus.setOnAction(e -> {
            item.setQuantity(item.getQuantity() + 1);
            getListView().refresh();
            controller.updateTotals();
        });

        minus.setOnAction(e -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
            } else {
                getListView().getItems().remove(item);
            }
            getListView().refresh();
            controller.updateTotals();
        });

        remove.setOnAction(e -> {
            getListView().getItems().remove(item);
            controller.updateTotals();
        });

        setGraphic(root);
    }

}
