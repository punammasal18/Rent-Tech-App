package com.eccomerce.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.List;

import com.eccomerce.Model.Productdetail;

import com.eccomerce.controller.FirebaseFetcher;
import com.eccomerce.controller.Navigator;


public class Detailpage2 {
    private String category;
    private String brand;

    public Detailpage2(String category, String brand) {
        this.category = category;
        this.brand = brand;
    }

    public Node getView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: black;");

        VBox content = new VBox(20);
        content.setPadding(new Insets(10));
        content.setAlignment(Pos.TOP_CENTER);

        // Top image
        ImageView girlImage = new ImageView(new Image("Assets/images/girl.png"));
        girlImage.setFitHeight(150);
        girlImage.setPreserveRatio(true);
        content.getChildren().add(girlImage);

        // Title
        Text title = new Text("Explore Our Laptops");
        title.setFont(Font.font("Arial", 28));
        title.setFill(Color.web("#FFFFFF"));
        title.setStyle("-fx-font-weight: bold; -fx-effect: dropshadow(gaussian, #6A0DAD, 5, 0.4, 0, 2);");
        content.getChildren().add(title);

        VBox cardsContainer = new VBox(15);
        cardsContainer.setPadding(new Insets(30));
        cardsContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
            "-fx-background: black;" +
            "-fx-background-color: black;" +
            "-fx-border-width: 0;" +
            "-fx-border-color: transparent;"
        );

        content.getChildren().add(scrollPane);
        root.setCenter(content);

        Button backButton = createPurpleButton("Back");
        backButton.setPrefWidth(200);
        backButton.setPrefHeight(40);
        // backButton.setOnAction(e -> Navigator.navigateBack());
        // ✅ Proper back button handler
backButton.setOnAction(e -> Navigator.navigateToDetail(this.category, null));


        HBox bottomBox = new HBox(backButton);
        bottomBox.setPadding(new Insets(15));
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setStyle("-fx-background-color: black;");
        root.setBottom(bottomBox);

        // Firebase fetch
        FirebaseFetcher.getProductsByCategoryAndBrandAsync(category.toLowerCase(), brand, (List<Productdetail> products) -> {
            System.out.println("Fetched " + products.size() + " items for category: " + category + ", brand: " + brand);

            for (Productdetail product : products) {
                VBox card = createProductCard(
                    product.getModel(),
                    product.getDeviceImageUrl(),
                    product.getChargerModel(),
                    "₹" + product.getPrice() 
                );

               card.setOnMouseClicked(event -> {
    Navigator.navigateToDetail3(category, brand, product.getModel());
});


                Platform.runLater(() -> cardsContainer.getChildren().add(card));
            }
        });

        return root;
    }

    private VBox createProductCard(String brandModel, String imageUrl, String charger, String price) {
    VBox card = new VBox(10);
    card.setPadding(new Insets(20));
    card.setAlignment(Pos.CENTER_LEFT);
    card.setStyle(
        "-fx-background-color: #1f1f1f;" +
        "-fx-background-radius: 12;" +
        "-fx-effect: dropshadow(gaussian, #6A0DAD, 8, 0, 0, 4);" +
        "-fx-border-width: 0;" +
        "-fx-border-color: transparent;"
    );

    HBox cardLayout = new HBox(20);
    cardLayout.setAlignment(Pos.CENTER_LEFT);

    ImageView productImage = new ImageView();
    try {
        Image image = new Image(imageUrl, 140, 110, true, true);
        productImage.setImage(image);
    } catch (Exception e) {
        e.printStackTrace();
    }

    VBox details = new VBox(6);
    details.setAlignment(Pos.CENTER_LEFT);

    // Split brand and model if needed
    String brand = brandModel.split(" ")[0];
    String model = brandModel.substring(brand.length()).trim();

    Text brandText = new Text(brand);
    brandText.setFill(Color.WHITE);
    brandText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    Text modelText = new Text(model);
    modelText.setFill(Color.LIGHTGRAY);
    modelText.setStyle("-fx-font-size: 14px;");

    Text chargerText = new Text("Charger: " + charger);
    chargerText.setFill(Color.LIGHTGRAY);
    chargerText.setStyle("-fx-font-size: 14px;");

    Text priceText = new Text("Price: " + price);
    priceText.setFill(Color.web("#9b59b6")); // Softer purple
    priceText.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

    details.getChildren().addAll(brandText, modelText, chargerText, priceText);
    cardLayout.getChildren().addAll(productImage, details);
    card.getChildren().add(cardLayout);

    return card;
}


    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-background-color: #6A0DAD;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-font-weight: bold;"
        );

        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: #8231c7;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-font-weight: bold;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: #6A0DAD;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-font-weight: bold;"
        ));
        return button;
    }
}