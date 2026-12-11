package com.cafe.Controllers;

import com.cafe.Classes.Products;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.HBox;
import com.cafe.Controllers.AppData;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class MenuController {
    @FXML private HBox menuFrameContainer;

    @FXML public void initialize() throws IOException {
        refreshMenuFrames();
    }
    public void refreshMenuFrames() throws IOException {
        menuFrameContainer.getChildren().clear();
        for(int i =0;i<AppData.products.size();i++){
            addFrame(AppData.products.get(i));
        }
    }

    public void addFrame(Products product) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/menuItemCell.fxml"));
        VBox frame = loader.load();
        adminMenuItemFrameCellController controller = loader.getController();
        controller.setData(product,this);
        menuFrameContainer.getChildren().add(frame);

    }







}
