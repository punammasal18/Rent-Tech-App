package com.eccomerce.view;

import com.eccomerce.controller.Navigator;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import com.eccomerce.Model.Productdetail;

import java.util.List;

public class VendorMyOrders {

    public Node getView(String vendorNumber) {
        VBox root = new VBox(30);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0f0f, #1a1a1a);");

        // === Title ===
        Label title = new Label("My Uploaded Products");
        title.setFont(new Font("Arial", 28));
        title.setStyle("-fx-text-fill: #d0aaff; -fx-effect: dropshadow(one-pass-box, purple, 10, 0.5, 0, 0);");
        root.getChildren().add(title);

        // === Products Grid ===
        FlowPane productContainer = new FlowPane();
        productContainer.setHgap(20);
        productContainer.setVgap(20);
        productContainer.setPadding(new Insets(10));
        productContainer.setPrefWrapLength(800);
        productContainer.setAlignment(Pos.CENTER);

        Firestore db = FirestoreClient.getFirestore();

        String[] categories = {"laptop", "mobile", "tablet"};
        System.out.println("Logged-in Vendor Number: " + vendorNumber);


for (String category : categories) {
    ApiFuture<QuerySnapshot> futureQuery = db
        .collection(category)
        .whereEqualTo("vendorNum", vendorNumber)
        .get();
 


    futureQuery.addListener(() -> {
        try {
            List<QueryDocumentSnapshot> documents = futureQuery.get().getDocuments();
            
            for (QueryDocumentSnapshot doc : documents) {
                   System.out.println("Raw Firestore Data: " + doc.getData());
    Productdetail product = doc.toObject(Productdetail.class);

    // 🔍 Print vendor number
    System.out.println("Vendor Number: " + product.getVendorNum());

    VBox productCard = createProductCard(
        product.getModel(),
        product.getChargerModel(),
        product.getDeviceImageUrl()
    );

    Platform.runLater(() -> productContainer.getChildren().add(productCard));
}

        } catch (Exception e) {
            e.printStackTrace();
        }
    }, Runnable::run);

}


        root.getChildren().add(productContainer);

        // === Back Button ===
        Button backButton = new Button("⮐ Back");
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #d0aaff;" +
            "-fx-font-size: 16px;" +
            "-fx-border-color: #d0aaff;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        );
        backButton.setOnMouseEntered(e -> backButton.setStyle(
            "-fx-background-color: #3a004f;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-border-color: #d0aaff;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        ));
        backButton.setOnMouseExited(e -> backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #d0aaff;" +
            "-fx-font-size: 16px;" +
            "-fx-border-color: #d0aaff;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        ));
        backButton.setOnAction(e -> Navigator.navigateBack());

        root.getChildren().add(backButton);
        VBox.setMargin(backButton, new Insets(30, 0, 0, 0));
        return root;
    }

    private VBox createProductCard(String model, String chargerModel, String imageUrl) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: #151515;" +
            "-fx-border-color: #a020f0;" +
            "-fx-border-radius: 15;" +
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(one-pass-box, purple, 6, 0.3, 0, 2);"
        );
        card.setPrefSize(200, 270);

        ImageView imageView = new ImageView();
        imageView.setFitHeight(120);
        imageView.setFitWidth(120);
        try {
            imageView.setImage(new Image(imageUrl, true));
        } catch (Exception e) {
            imageView.setImage(new Image("https://via.placeholder.com/120"));
        }

        Label modelLabel = new Label("Model: " + model);
        modelLabel.setFont(Font.font(14));
        modelLabel.setStyle("-fx-text-fill: #eeeeee;");

        Label chargerLabel = new Label("Charger: " + chargerModel);
        chargerLabel.setFont(Font.font(13));
        chargerLabel.setStyle("-fx-text-fill: #bbbbbb;");

        card.getChildren().addAll(imageView, modelLabel, chargerLabel);
        return card;
    }
}
