package com.eccomerce.view;


import com.eccomerce.Model.Selectedfilter;
import com.eccomerce.controller.FirebaseFetcher;
import com.eccomerce.controller.Navigator;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;


public class Detailpage {
    private String category;

    public Detailpage(String category, String brand) {
        this.category = category;
        Selectedfilter.selectedCategory = this.category;
    }

    public Node getView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #000000;");

        Label title = new Label("Select Brand");
        title.setFont(Font.font("Segoe UI", 44));
        title.setTextFill(Color.web("#FFFFFF"));
        title.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-effect: dropshadow(gaussian, rgba(106,13,173,0.8), 10, 0.3, 2, 2);" +
                "-fx-letter-spacing: 2px;"
        );

        GridPane brandGrid = new GridPane();
        brandGrid.setHgap(60);
        brandGrid.setVgap(40);
        brandGrid.setAlignment(Pos.CENTER);

        // 🔁 Async Brand Fetch from Firebase
        FirebaseFetcher.getBrandsByCategoryAsync(category, brands -> {
            Platform.runLater(() -> {
                if (brands.isEmpty()) {
                    Label noData = new Label("No brands found for category: " + category);
                    noData.setTextFill(Color.RED);
                    brandGrid.add(noData, 0, 0);
                } else {
                    int col = 0, row = 0;
                    for (String brand : brands) {
                        Button btn = createBrandButton(brand);
                        brandGrid.add(btn, col, row);
                        col++;
                        if (col > 1) {
                            col = 0;
                            row++;
                        }
                    }
                }
            });
        });

        VBox contentBox = new VBox(40, title, brandGrid);
        contentBox.setPadding(new Insets(50, 0, 50, 80));
        contentBox.setAlignment(Pos.CENTER_LEFT);

        Image image = new Image("Assets/images/Agirl.png");
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(400);
        imageView.setPreserveRatio(true);

        VBox imageBox = new VBox(imageView);
        imageBox.setAlignment(Pos.BOTTOM_RIGHT);
        imageBox.setPadding(new Insets(0, 50, 50, 0));

        Button backButton = createPurpleButton("Back");
        backButton.setPrefWidth(200);
        backButton.setPrefHeight(40);
        backButton.setOnAction(e -> {
            Navigator.navigateTo("home");
            System.out.println("Back button pressed");
        });

        HBox bottomBar = new HBox(backButton);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(10));

        root.setLeft(contentBox);
        root.setRight(imageBox);
        root.setBottom(bottomBar);

        return root;
    }

    private Button createBrandButton(String brandName) {
        Button button = new Button(brandName);
        button.setFont(Font.font("Arial", 22));
        button.setPrefSize(200, 80);
        button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 20;");

        DropShadow shadow = new DropShadow();
        shadow.setRadius(5);
        shadow.setColor(Color.web("#A16AE8"));
        button.setEffect(shadow);

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-background-color: #8B2EFF; -fx-text-fill: white; -fx-background-radius: 20;")
        );
        button.setOnMouseExited(e ->
                button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 20;")
        );

        button.setOnAction(e -> {
            Selectedfilter.selectedBrand = brandName;
            System.out.println("✅ Brand selected: " + Selectedfilter.selectedBrand);
            Navigator.navigateToDetailWithCategoryAndBrand(this.category, brandName);
            
        });

        return button;
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", 18));
        button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 20;");
        return button;
    }
}