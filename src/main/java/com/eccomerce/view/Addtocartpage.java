package com.eccomerce.view;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import com.eccomerce.Model.CartManager;
import com.eccomerce.Model.Productdetail;
import com.eccomerce.Model.SelectedProduct;
import com.eccomerce.controller.Navigator;

public class Addtocartpage {

    public Node getView() {
        Text title = new Text("🛒 Your Cart");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setFill(Color.web("#E0E0E0")); // light gray for dark bg

        ListView<Productdetail> cartListView = new ListView<>();
        cartListView.setItems((ObservableList<Productdetail>) CartManager.getCartItems());

        // ✅ Use solid color background to avoid ClassCastException
        cartListView.setStyle("""
            -fx-background-color: transparent;
            -fx-control-inner-background: #2C003E;
            -fx-border-color: transparent;
            -fx-background-insets: 0;
            -fx-padding: 10;
        """);

        cartListView.setPrefHeight(520);

        cartListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Productdetail item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(createCartItem(
                            item.getModel(),
                            item.getChargerModel(),
                            "₹" + item.getPrice(),
                            item.getDeviceImageUrl(),
                            item));
                    setBackground(new Background(new BackgroundFill(Color.web("#2C003E"), CornerRadii.EMPTY, Insets.EMPTY)));
                }
            }
        });

        Button backBtn = new Button("← Back");
        backBtn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        backBtn.setPrefWidth(120);
        backBtn.setStyle("""
            -fx-background-color: #2E2E2E;
            -fx-text-fill: #CCCCCC;
            -fx-background-radius: 10;
            -fx-border-color: #555;
            -fx-border-radius: 10;
        """);

        backBtn.setOnAction(e -> Navigator.navigateBack());

        VBox layout = new VBox(25, title, cartListView, backBtn);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(30, 40, 30, 40));
        layout.setStyle("-fx-background-color: transparent;");

        StackPane root = new StackPane(layout);
        root.setStyle("-fx-background-color: #121212;"); // dark background

        return root;
    }

    private HBox createCartItem(String name, String model, String price, String imagePath, Productdetail item) {
        ImageView imageView = new ImageView();
        try {
            imageView.setImage(new Image(imagePath));
        } catch (Exception e) {
            imageView.setImage(new Image("Assets/images/default.png"));
        }
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);

        VBox imgBox = new VBox(imageView);
        imgBox.setAlignment(Pos.CENTER);
        imgBox.setPadding(new Insets(0, 20, 0, 0));

        Text nameText = createStyledText("Name: " + name, true);
        Text modelText = createStyledText("Model: " + model, false);
        Text priceText = createStyledText("Price: " + price, true);

        Button removeBtn = new Button("Remove");
        removeBtn.setFont(Font.font("Segoe UI", 13));
        removeBtn.setStyle("""
            -fx-background-color: #B71C1C;
            -fx-text-fill: white;
            -fx-background-radius: 6;
        """);

        removeBtn.setOnAction(e -> {
            CartManager.removeFromCart(item);
            System.out.println("Removed from cart: " + name);
        });

        Button buyNowBtn = new Button("Buy Now");
        buyNowBtn.setFont(Font.font("Segoe UI", 13));
        buyNowBtn.setStyle("""
            -fx-background-color: #7C4DFF;
            -fx-text-fill: white;
            -fx-background-radius: 6;
        """);

        buyNowBtn.setOnAction(e -> {
            System.out.println("🛍 Buy Now clicked for: " + name);
            SelectedProduct.setProduct(item);
            Navigator.navigateTo("buynow");
        });

        HBox buttonBox = new HBox(10, removeBtn, buyNowBtn);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        VBox detailsBox = new VBox(6, nameText, modelText, priceText, buttonBox);
        detailsBox.setAlignment(Pos.CENTER_LEFT);

        HBox cartItem = new HBox(20, imgBox, detailsBox);
        cartItem.setPadding(new Insets(12));
        cartItem.setStyle("""
            -fx-background-color: #1F1F1F;
            -fx-border-color: #333333;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0.5, 0, 1);
        """);

        return cartItem;
    }

    private Text createStyledText(String text, boolean isBold) {
        Text styled = new Text(text);
        styled.setFont(Font.font("Segoe UI", isBold ? FontWeight.SEMI_BOLD : FontWeight.NORMAL, 15));
        styled.setFill(Color.web("#E0E0E0"));
        return styled;
    }
}
