package com.cafe.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import java.io.File;

import javafx.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;


public class PrimaryController {
    Stage stage;
    Scene scene;
    Scene previousScene;
    Parent root;

    public void switchScene(ActionEvent event, FXMLLoader loader) throws IOException {

        root = loader.load();
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        if (stage.getScene() != null) {
            stage.getScene().setRoot(root);
            if (getClass().getResource("/styles/app.css") != null) {
                String css = getClass().getResource("/styles/app.css").toExternalForm();
                if (!stage.getScene().getStylesheets().contains(css)) {
                    stage.getScene().getStylesheets().add(css);
                }
            }
        } else {
            scene = new Scene(root);
            if (getClass().getResource("/styles/app.css") != null) {
                scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
            }
            stage.setScene(scene);
        }
        stage.show();
    }

    public void giveError(String error,Label errorLabel){
        errorLabel.setText(error);
        errorLabel.setVisible(true);
    }

    public String pickAndSaveImage(ActionEvent e,String title) throws IOException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files","*.png","*.jpg","*.jpeg"));
        Stage imageSelect = (Stage)((Node)e.getSource()).getScene().getWindow();
        File selectedImage = fileChooser.showOpenDialog(stage);

        Path uploadPath = Paths.get("uploaded_images");
        if(!Files.exists(uploadPath)){
            Files.createDirectories(uploadPath);
        }

        String fileName = System.currentTimeMillis()+"_"+ selectedImage.getName();
        Path path = uploadPath.resolve(fileName);

        Files.copy(selectedImage.toPath(), path , StandardCopyOption.REPLACE_EXISTING);
        return "uploaded_images/"+fileName;
    }
}
