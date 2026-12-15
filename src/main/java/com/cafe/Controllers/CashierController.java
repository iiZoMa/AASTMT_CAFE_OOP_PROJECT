package com.cafe.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import javax.swing.*;
import java.io.IOException;

public class CashierController extends PrimaryController{
    @FXML
    private Label nameLabel;

    public void displayName(String name){
        nameLabel.setText("Hello " + name);
    }

    public void signout(ActionEvent e) throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Sign out?");
        alert.setHeaderText("You are about to sign out!");
        alert.setContentText("Are you sure you want to proceed?");


        if(alert.showAndWait().get() == ButtonType.OK){
            AppData.currentuser = null;
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/accountCreationScene.fxml"));
            switchScene(e,loader);
        }
    }

    public void accessOptions(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierMenuOrders.fxml"));
        switchScene(e,loader);
    }
}
