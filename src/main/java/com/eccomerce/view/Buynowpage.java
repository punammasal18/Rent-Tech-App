package com.eccomerce.view;

import com.eccomerce.Model.Productdetail;
import com.eccomerce.Model.SelectedProduct;
import com.eccomerce.controller.Navigator;

import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Buynowpage {

    private final Label totalPriceLabel = new Label();

    public Node getView() {
        Productdetail product = SelectedProduct.getProduct();

        if (product == null) {
            Label error = new Label("No product selected for purchase.");
            error.setTextFill(Color.RED);
            error.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            return new StackPane(error);
        }

        // === Device Image ===
        Image image;
        try {
            image = new Image(product.getDeviceImageUrl(), 130, 130, false, false);
        } catch (Exception e) {
            image = new Image("/Assets/images/boyimage.png", 130, 130, false, false);
        }
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(130);
        imageView.setFitHeight(130);
        VBox imageBox = new VBox(imageView);
        imageBox.setAlignment(Pos.TOP_CENTER);

        // === Product Info ===
        Label nameLabel = new Label("Product Name: " + product.getModel());
        nameLabel.setFont(Font.font("Tahoma", FontWeight.BOLD, 16));
        nameLabel.setTextFill(Color.WHITE);

        Label descLabel = new Label("Charger Model: " + product.getChargerModel());
        descLabel.setFont(Font.font("Tahoma", 15));
        descLabel.setTextFill(Color.LIGHTGRAY);
        descLabel.setWrapText(true);

        Label specsLabel = new Label("Specifications:");
        specsLabel.setFont(Font.font("Tahoma", FontWeight.BOLD, 14));
        specsLabel.setTextFill(Color.WHITE);

        Label spec1 = new Label("- Screen: 15.6'' FHD");
        Label spec2 = new Label("- Battery: 5000mAh");
        Label spec3 = new Label("- Warranty: 1 year");
        for (Label label : new Label[]{spec1, spec2, spec3}) {
            label.setFont(Font.font("Tahoma", 15));
            label.setTextFill(Color.WHITE);
        }
        VBox specsBox = new VBox(5, spec1, spec2, spec3);

        // === Price ===
        String price = product.getPrice();
        Label priceLabel = new Label("Price: ₹" + price);
        priceLabel.setFont(Font.font("Tahoma", FontWeight.BOLD, 16));
        priceLabel.setTextFill(Color.WHITE);

        Label totalTextLabel = new Label("Total Price:");
        totalTextLabel.setFont(Font.font("Tahoma", FontWeight.BOLD, 16));
        totalTextLabel.setTextFill(Color.WHITE);

        totalPriceLabel.setFont(Font.font("Tahoma", FontWeight.BOLD, 16));
        totalPriceLabel.setTextFill(Color.LIGHTGREEN);
        totalPriceLabel.setText("₹" + price); // initially same

        VBox textBox = new VBox(10,
                nameLabel,
                descLabel,
                specsLabel,
                specsBox,
                priceLabel,
                totalTextLabel,
                totalPriceLabel
        );
        textBox.setAlignment(Pos.TOP_LEFT);

        HBox topBox = new HBox(30, imageBox, textBox);
        topBox.setAlignment(Pos.CENTER_LEFT);

        VBox containerBox = new VBox(20, topBox);
        containerBox.setPadding(new Insets(20));
        containerBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-border-color: white; -fx-border-radius: 15; -fx-background-radius: 15;");
        containerBox.setMaxWidth(650);

        // === Buttons
        Button buyNowBtn = new Button("Buy Now");
       buyNowBtn.setOnAction(event -> {
    Paymentpage paymentPage = new Paymentpage();
    paymentPage.showPaymentPopup(() -> {
        Navigator.navigateBack();; // 👈 Replace with your actual target page ID
    });
});

        styleButton(buyNowBtn);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(event -> Navigator.navigateBack());
        styleButton(cancelBtn);

        HBox buttonBox = new HBox(30, buyNowBtn, cancelBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(40, containerBox, buttonBox);
        layout.setPadding(new Insets(50));
        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(800);
        layout.setMaxHeight(600);
        layout.setStyle("-fx-background-color: transparent;");

        // === Gradient Background
        Stop[] stops = new Stop[] {
            new Stop(0, Color.web("#6A0DAD")),
            new Stop(1, Color.web("#000000"))
        };
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops);
        BackgroundFill bgFill = new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY);
        Background background = new Background(bgFill);

        StackPane root = new StackPane(layout);
        root.setBackground(background);
        root.setPrefSize(900, 650);

        return root;
    }

    private void styleButton(Button btn) {
        btn.setFont(Font.font("Arial", 14));
        btn.setPrefSize(150, 40);
        btn.setStyle("-fx-background-color: linear-gradient(to right, #6A0DAD, #8A2BE2); -fx-text-fill: white; -fx-background-radius: 10;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: linear-gradient(to right, #8A2BE2, #6A0DAD); -fx-text-fill: white; -fx-background-radius: 10;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: linear-gradient(to right, #6A0DAD, #8A2BE2); -fx-text-fill: white; -fx-background-radius: 10;"));
    }
}
