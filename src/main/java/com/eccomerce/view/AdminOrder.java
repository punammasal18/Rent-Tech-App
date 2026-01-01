package com.eccomerce.view;

import java.util.List;

import com.eccomerce.controller.Navigator;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.firebase.cloud.FirestoreClient;

import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class AdminOrder {

    VBox cardContainer;

    public Node getView() {
        Label titleLabel = new Label("🛒 Order Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 30));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setPadding(new Insets(0, 0, 20, 0));

        cardContainer = new VBox(15);
        cardContainer.setAlignment(Pos.TOP_CENTER);
        cardContainer.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(cardContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefViewportHeight(500);
        scrollPane.viewportBoundsProperty().addListener((obs, oldVal, newVal) -> {
            scrollPane.setVvalue(scrollPane.getVmin());
        });

        Button backButton = new Button("Back");
        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        backButton.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 20;");
        backButton.setPadding(new Insets(8, 20, 8, 20));
        backButton.setOnAction(event -> Navigator.navigateBack());

        VBox root = new VBox(10, titleLabel, scrollPane, backButton);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #121212;");
        root.setAlignment(Pos.TOP_CENTER);

        // ✅ Fetch Firestore data in background thread
        new Thread(() -> {
            try {
                Firestore db = FirestoreClient.getFirestore();
                ApiFuture<QuerySnapshot> future = db.collection("rentals").get();
                List<QueryDocumentSnapshot> documents = future.get().getDocuments();

                for (QueryDocumentSnapshot doc : documents) {
                    String orderId = doc.getId();
                    String productName = doc.getString("brand") + " Charger";
                    String chargerModel = doc.getString("modelName");

                    String rental = "N/A";
                    Object rentalDaysObj = doc.get("rentalDays");

                    if (rentalDaysObj instanceof Number) {
                        rental = ((Number) rentalDaysObj).longValue() + " days";
                    } else if (rentalDaysObj instanceof String) {
                        try {
                            long rentalDays = Long.parseLong((String) rentalDaysObj);
                            rental = rentalDays + " days";
                        } catch (NumberFormatException e) {
                            System.err.println("⚠ Invalid rentalDays string: " + rentalDaysObj);
                        }
                    } else if (rentalDaysObj != null) {
                        System.err.println("⚠ Unknown type for rentalDays: " + rentalDaysObj.getClass());
                    }

                    String amountStr = doc.getString("amount");
                    Long amountVal = 0L;
                    if (amountStr != null) {
                        try {
                            amountVal = Long.parseLong(amountStr);
                        } catch (NumberFormatException e) {
                            System.err.println("⚠ Invalid amount: " + amountStr);
                        }
                    }
                    String price = "₹" + amountVal;

                    String image = doc.getString("chargerImg");
                    String username = doc.getString("userName");
                    String phone = doc.getString("userNum");
               

                    VBox card = createOrderCard(orderId, productName, chargerModel, rental, price, image, username, phone);

                    Platform.runLater(() -> cardContainer.getChildren().add(0, card)); // ✅ Add at top
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        return root;
    }

    private VBox createOrderCard(String orderId, String productName, String charger, String rental, String amount, String imageUrl,
                                 String username, String userNumber) {
        ImageView productImage;

        try {
            if (imageUrl != null && !imageUrl.isEmpty()) {
                productImage = new ImageView(new Image(imageUrl, true));
            } else {
                productImage = new ImageView(new Image(getClass().getResource("/images/default.png").toExternalForm()));
            }
        } catch (Exception e) {
            productImage = new ImageView(new Image("https://via.placeholder.com/100"));
        }

        productImage.setFitWidth(100);
        productImage.setFitHeight(100);
        VBox imageBox = new VBox(productImage);
        imageBox.setPadding(new Insets(10));
        imageBox.setStyle("-fx-background-color: #222222; -fx-background-radius: 12;");
        imageBox.setAlignment(Pos.CENTER);

        Label product = new Label("Product: " + productName);
        Label chargerLabel = new Label("Charger: " + charger);
        Label rentalLabel = new Label("Rental: " + rental);
        Label statusLabel = new Label("Status: Pending");
     /*    Label amountLabel = new Label("Amount: " + amount); */
        Label usernameLabel = new Label("Username: " + username);
        Label numberLabel = new Label("Contact: " + userNumber);
   

        VBox infoBox = new VBox(5, product, chargerLabel, rentalLabel, statusLabel,
                usernameLabel, numberLabel);
        infoBox.setPadding(new Insets(10));
        infoBox.getChildren().forEach(label -> {
            ((Label) label).setTextFill(Color.WHITE);
            ((Label) label).setFont(Font.font("Segoe UI", 14));
        });

        Button acceptBtn = new Button("✅ Accept");
        Button rejectBtn = new Button("❌ Reject");

        styleActionButton(acceptBtn);
        styleActionButton(rejectBtn);

        VBox card = new VBox();

        acceptBtn.setOnAction(e -> {
            updateOrderStatus(orderId, "Accepted");
            statusLabel.setText("Status: Accepted");
            acceptBtn.setText("✅ Accepted");
            acceptBtn.setDisable(true);
            rejectBtn.setVisible(false);
        });

        rejectBtn.setOnAction(e -> {
            Firestore db = FirestoreClient.getFirestore();
            db.collection("rentals").document(orderId).delete()
                .addListener(() -> {
                    System.out.println("❌ Order deleted");
                    Platform.runLater(() -> cardContainer.getChildren().remove(card));
                }, Runnable::run);
        });

        HBox buttonBox = new HBox(10, acceptBtn, rejectBtn);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        HBox top = new HBox(15, imageBox, infoBox);
        card.getChildren().addAll(top, buttonBox);
        card.setPadding(new Insets(10));
        card.setSpacing(10);
        card.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 15;");
        card.setMaxWidth(750);

        return card;
    }

    private void styleActionButton(Button button) {
        button.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 12;");
        button.setPadding(new Insets(6, 15, 6, 15));
    }

    public static void updateOrderStatus(String orderId, String newStatus) {
        Firestore db = FirestoreClient.getFirestore();
        db.collection("rentals").document(orderId)
            .update("status", newStatus)
            .addListener(() -> System.out.println("Order status updated to " + newStatus), Runnable::run);
    }
}
