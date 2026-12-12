package com.cafe.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Label;

import javafx.event.ActionEvent;
import java.io.IOException;


public class PrimaryController {
    Stage stage;
    Scene scene;
    Scene previousScene;
    Parent root;

    public void switchScene(ActionEvent event, FXMLLoader loader) throws IOException {

        root = loader.load();
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void giveError(String error,Label errorLabel){
        errorLabel.setText(error);
        errorLabel.setVisible(true);
    }
}
