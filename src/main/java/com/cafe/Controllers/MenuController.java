package com.cafe.Controllers;

import com.cafe.Classes.Products;
import com.cafe.Classes.foodCategory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import com.cafe.Controllers.AppData;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.cafe.Controllers.AppData.products;

public class MenuController extends PrimaryController{
    @FXML private VBox categoriesContainer;

    private String imagePath;
    @FXML private ImageView productImagePreview;

    @FXML private ListView assignedListView,inventoryListView;


    @FXML public void initialize() throws IOException {
        refreshMenuFrames();
    }
    public void refreshMenuFrames() throws IOException {
        categoriesContainer.getChildren().clear();
        for (foodCategory category : foodCategory.values()) {
            List<Products> matchingProducts = new ArrayList<>();
            for (int i = 0; i< products.size(); i++) {
                if (products.get(i).getCategory() == category) {
                    matchingProducts.add(products.get(i));
                }
            }

            if (matchingProducts.isEmpty()) {
                continue;
            }

            Label categoryTitle = new Label(category.toString());

            HBox row = new HBox(15);
            row.setPadding(new Insets(10));

            for (Products product : matchingProducts) {
                VBox frame = loadProductframe(product);
                row.getChildren().add(frame);
            }

            ScrollPane horizontalScroll = new ScrollPane(row);
            horizontalScroll.setFitToHeight(true);
            horizontalScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            horizontalScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            horizontalScroll.setPrefHeight(235);


            VBox sectionBox = new VBox(8, categoryTitle, horizontalScroll);
            categoriesContainer.getChildren().add(sectionBox);
        }
    }

    private VBox loadProductframe(Products product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/menuItemCell.fxml"));
            VBox frame = loader.load();

            adminMenuItemFrameCellController cardController = loader.getController();
            cardController.setData(product, this);

            return frame;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void addFrame(Products product) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/menuItemCell.fxml"));
        VBox frame = loader.load();
        adminMenuItemFrameCellController controller = loader.getController();
        controller.setData(product,this);
        categoriesContainer.getChildren().add(frame);

    }

    @FXML public void chooseImage(ActionEvent e) throws IOException {
        String path = pickAndSaveImage(e,"Choose an image");
        imagePath = path;
        productImagePreview.setImage(new Image(new File(path).toURI().toString()));

    }









}
