package com.cafe.Controllers;

import com.cafe.Users.Customer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.event.ActionEvent;

import java.io.IOException;


public class CustomerController extends PrimaryController {
    @FXML
    private Label nameLabel;
    @FXML
    private Button signoutButton;

    @FXML
    public void initialize() {
        if (AppData.currentuser != null) {
            displayName(AppData.currentuser.getFirstName());
        }
    }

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
        Node clickedButton = (Node)e.getSource();
        String buttonId = clickedButton.getId();
        FXMLLoader loader;
        if("menuAccess".equals(buttonId)){
            loader = new FXMLLoader(getClass().getResource("/Scenes/CustomerMenu.fxml"));
            switchScene(e,loader);
        }
    }

}
