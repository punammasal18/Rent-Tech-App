package com.eccomerce.view;

import com.eccomerce.Model.CartManager;
import com.eccomerce.Model.Productdetail;
import com.eccomerce.controller.FirebaseFetcher;
import com.eccomerce.controller.Navigator;
import javafx.util.Duration;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class Detailpage3 {

    private final String category;
    private final String brand;
    private final String model;

    public Detailpage3(String category, String brand, String model) {
        this.category = category;
        this.brand = brand;
        this.model = model;
    }

    public Node getView() {
        VBox root = new VBox(25);
        root.setStyle("-fx-background-color: black;");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        StackPane rootLayout = new StackPane(root);

        Text title = new Text("Buy Devices OR Charger Rent");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        title.setFill(Color.web("#8c74beff"));
        root.getChildren().add(title);

        HBox cardRow = new HBox(40);
        cardRow.setAlignment(Pos.CENTER);
        root.getChildren().add(cardRow);

        ProgressIndicator loading = new ProgressIndicator();
        root.getChildren().add(loading);

        FirebaseFetcher.getSafeProductDetailsAsync(category, brand, model, (Productdetail detail) -> {
            Platform.runLater(() -> {
                root.getChildren().remove(loading);
                if (detail != null) {
                    VBox laptopCard = createLaptopCard(detail, rootLayout); // ✅ pass rootLayout

                    VBox chargerCard = createChargerCard(detail);

                    cardRow.getChildren().addAll(laptopCard, chargerCard);
                } else {
                    VBox notFound = new VBox(new Text("❌ No product details available."));
                    notFound.setStyle("-fx-background-color: #330000; -fx-background-radius: 10;");
                    notFound.setAlignment(Pos.CENTER);
                    notFound.setPadding(new Insets(20));
                    cardRow.getChildren().add(notFound);
                }
            });
        });

        Button backButton = createPurpleButton("Back");
        backButton.setPrefSize(200, 40);
        backButton.setOnAction(e -> Navigator.navigateToDetail2WithBrandAndCategory(category, brand));

        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.CENTER);
        backBox.setPadding(new Insets(20, 0, 0, 0));
        root.getChildren().add(backBox);

        return rootLayout; // ✅ return StackPane
    }

    private VBox createLaptopCard(Productdetail detail, StackPane rootLayout) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(340);
        card.setStyle(
                "-fx-background-color: #121212; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(106,13,173,0.4), 10, 0.5, 0, 5);");

        ImageView laptopImage = new ImageView(new Image(detail.getDeviceImageUrl(), true));
        laptopImage.setFitWidth(180);
        laptopImage.setPreserveRatio(true);
        laptopImage.setSmooth(true);

        Text brandText = new Text("Brand: " + detail.getBrand());
        brandText.setFill(Color.web("#B388FF"));
        brandText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));

        Text modelText = new Text("Model: " + detail.getModel());
        modelText.setFill(Color.LIGHTGRAY);
        modelText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));

        Text statusText = new Text("Includes: Available");
        statusText.setFill(Color.LIGHTGREEN);
        statusText.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));

        Text descText = new Text(detail.getDescription());
        descText.setFill(Color.web("#CCCCCC"));
        descText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        descText.setWrappingWidth(280);

        Text priceText = new Text("Price: ₹" + detail.getPrice() /* + " / week" */);
        priceText.setFill(Color.web("#BB86FC"));
        priceText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER);

        Button cartBtn = createPurpleButton("Add to Cart");

        cartBtn.setOnAction(e -> {

            CartManager.addToCart(detail);

            System.out.println("✅ Added to cart: " + detail.getModel());

            Label successMsg = new Label("✅ " + detail.getModel() + " added to cart!");
            successMsg.setStyle(
                    "-fx-background-color: #4CAF50;" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 10px 20px;" +
                            "-fx-background-radius: 10px;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;");

            successMsg.setOpacity(0);

            StackPane.setAlignment(successMsg, Pos.TOP_CENTER);
            rootLayout.getChildren().add(successMsg); // ✅ now works

            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), successMsg);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            PauseTransition pause = new PauseTransition(Duration.seconds(2));

            FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), successMsg);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);

            fadeOut.setOnFinished(ev -> rootLayout.getChildren().remove(successMsg));

            SequentialTransition sequence = new SequentialTransition(fadeIn, pause, fadeOut);
            sequence.play();
        });

        Tooltip.install(cartBtn, new Tooltip("Save to cart"));
        buttonBox.getChildren().add(cartBtn);

        card.getChildren().addAll(
                laptopImage, brandText, modelText, statusText,
                descText, priceText, buttonBox);
        System.out.println("Model: " + detail.getModel());
        System.out.println("Charger: " + detail.getChargerModel());
        System.out.println("Image: " + detail.getDeviceImageUrl());
        System.out.println("Price: " + detail.getPrice());
        return card;
    }

    // private VBox createChargerCard(String imageUrl, String model, String status,
    // String price) {
    // VBox card = new VBox(14);
    // card.setPadding(new Insets(20));
    // card.setAlignment(Pos.CENTER);
    // card.setPrefWidth(340);
    // card.setStyle(
    // "-fx-background-color: #121212; -fx-background-radius: 16; -fx-effect:
    // dropshadow(gaussian, rgba(106,13,173,0.4), 10, 0.5, 0, 5);");

    // ImageView chargerImage = new ImageView(new Image(imageUrl, true));
    // chargerImage.setFitWidth(160);
    // chargerImage.setPreserveRatio(true);

    // Text modelText = new Text("Model: " + model);
    // modelText.setFill(Color.web("#B388FF"));
    // modelText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

    // Text statusText = new Text("Includes: " + status);
    // statusText.setFill(Color.LIGHTGREEN);
    // statusText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));

    // Text priceText = new Text("Price: " + price);
    // priceText.setFill(Color.web("#BB86FC"));
    // priceText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));

    // Button rentBtn = createPurpleButton("Rent");
    // rentBtn.setOnAction(e -> Navigator.navigateToRentConfirm(category, model));

    // Tooltip.install(rentBtn, new Tooltip("Rent this charger"));

    // card.getChildren().addAll(chargerImage, modelText, statusText, priceText,
    // rentBtn);
    // return card;
    // }
    private VBox createChargerCard(Productdetail detail) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(340);
        card.setStyle(
                "-fx-background-color: #121212; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(106,13,173,0.4), 10, 0.5, 0, 5);");
        ImageView chargerImage = new ImageView(new Image(detail.getChargerImageUrl(), true));
        chargerImage.setFitWidth(180);
        chargerImage.setPreserveRatio(true);
        chargerImage.setSmooth(true);

        Text chargerModelText = new Text("Model: " + detail.getChargerModel());
        chargerModelText.setFill(Color.LIGHTGRAY);
        chargerModelText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));

        Text brandText = new Text("Brand: " + detail.getBrand());
        brandText.setFill(Color.web("#B388FF"));
        brandText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));

        Text priceText = new Text("Price: ₹" + detail.getChargerPrice() );
        priceText.setFill(Color.web("#BB86FC"));
        priceText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        Button rentBtn = createPurpleButton(" On Rent");
        /*
         * rentBtn.setPrefWidth(140);
         * rentBtn.
         * setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 8; -fx-font-weight: bold;"
         * );
         * rentBtn.setOnMouseEntered(e -> rentBtn.
         * setStyle("-fx-background-color: #45A049; -fx-text-fill: white; -fx-background-radius: 8; -fx-font-weight: bold;"
         * ));
         * rentBtn.setOnMouseExited(e -> rentBtn.
         * setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 8; -fx-font-weight: bold;"
         * ));
         */
        rentBtn.setOnAction(e -> Navigator.navigateToRentScreen(detail));

        card.getChildren().addAll(chargerImage, brandText, chargerModelText, priceText, rentBtn);
        return card;
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-weight: bold;");
        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: #8231c7; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-weight: bold;"));
        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-weight: bold;"));
        return button;
    }
}