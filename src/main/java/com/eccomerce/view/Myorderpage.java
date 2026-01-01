package com.eccomerce.view;

import java.util.List;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.controller.Navigator;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class Myorderpage {

    private VBox ordersBox;

    public Node getView() {
        VBox contentBox = new VBox(30);
        contentBox.setPadding(new Insets(30));
        contentBox.setStyle("-fx-background-color: black;");
        contentBox.setAlignment(Pos.TOP_CENTER);

        Text title = new Text("🧾 My Orders");
        title.setFont(Font.font("Verdana", 30));
        title.setFill(Color.web("#DA70D6"));
        title.setEffect(new DropShadow(10, Color.web("#8A2BE2")));

        ordersBox = new VBox(20);
        ordersBox.setPadding(new Insets(20));
        ordersBox.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(ordersBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: black; -fx-border-color: transparent;");
        scrollPane.setMaxHeight(400);

        loadOrdersFromFirestore();

        Button refreshBtn = createPurpleButton("🔄 Refresh");
        refreshBtn.setPrefWidth(150);
        refreshBtn.setOnAction(e -> {
            ordersBox.getChildren().clear();
            loadOrdersFromFirestore();
        });

        Button backBtn = createPurpleButton("⬅ Back");
        backBtn.setPrefWidth(150);
        backBtn.setOnAction(e -> Navigator.navigateBack());

        VBox buttonBox = new VBox(10, refreshBtn, backBtn);
        buttonBox.setAlignment(Pos.CENTER);

        contentBox.getChildren().addAll(title, scrollPane, buttonBox);
        return contentBox;
    }

    private void loadOrdersFromFirestore() {
        Firestore db = FirestoreClient.getFirestore();
        String currentUserId = LoggedInUserHolder.getUser().getUserId();

        db.collection("rent_orders")
            .whereEqualTo("userId", currentUserId)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    System.err.println("🔥 Listen failed: " + error.getMessage());
                    Platform.runLater(() -> {
                        Text errorText = new Text("Error fetching orders.");
                        errorText.setFill(Color.RED);
                        ordersBox.getChildren().setAll(errorText);
                    });
                    return;
                }

                Platform.runLater(() -> {
                    ordersBox.getChildren().clear();

                    if (snapshots == null || snapshots.isEmpty()) {
                        Text noOrders = new Text("No orders found.");
                        noOrders.setFill(Color.GRAY);
                        noOrders.setFont(Font.font("Segoe UI", 16));
                        ordersBox.getChildren().add(noOrders);
                        return;
                    }

                    List<QueryDocumentSnapshot> docs = new java.util.ArrayList<>(snapshots.getDocuments());

docs.sort((doc1, doc2) -> {
    String status1 = doc1.getString("status");
    String status2 = doc2.getString("status");
    return Boolean.compare(!"Accepted".equalsIgnoreCase(status1), !"Accepted".equalsIgnoreCase(status2));
});

for (QueryDocumentSnapshot doc : docs) {
    String docId = doc.getId();
    String model = doc.getString("model");
    String vendor = doc.getString("vendorName");
    String fallbackStatus = doc.getString("status");
    String rentalId = doc.getString("rentalId"); // Needed for status sync
    String startDate = doc.getString("startDate");
    String endDate = doc.getString("endDate");

    String chargerPriceRaw = String.valueOf(doc.get("chargerPrice"));
    String rentalDays = String.valueOf(doc.get("rentalDays"));
    String amountText = "₹" + chargerPriceRaw + " for " + rentalDays + " days";

    // ✅ Safety check: rentalId must not be null or empty
    if (rentalId == null || rentalId.trim().isEmpty()) {
        System.out.println("⚠️ Skipping order " + docId + " due to missing rentalId");
        VBox card = createOrderCard(model, fallbackStatus, rentalDays, amountText, vendor, startDate, endDate, docId);
        ordersBox.getChildren().add(card);
        continue;
    }

    Firestore db2 = FirestoreClient.getFirestore();
    ApiFuture<DocumentSnapshot> future = db2.collection("rentals").document(rentalId).get();

    new Thread(() -> {
        try {
            DocumentSnapshot rentalSnapshot = future.get();
            String updatedStatus = fallbackStatus;
            if (rentalSnapshot.exists() && rentalSnapshot.getString("status") != null) {
                updatedStatus = rentalSnapshot.getString("status");
            }

            String finalStatus = updatedStatus;
            Platform.runLater(() -> {
                VBox card = createOrderCard(model, finalStatus, rentalDays, amountText, vendor, startDate, endDate, docId);
                ordersBox.getChildren().add(card);
            });
        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() -> {
                VBox card = createOrderCard(model, fallbackStatus, rentalDays, amountText, vendor, startDate, endDate, docId);
                ordersBox.getChildren().add(card);
            });
        }
    }).start();
}

                });
            });
    }

    private VBox createOrderCard(String deviceName, String status, String rentalDays, String chargerPrice, String vendorName, String startDate, String endDate, String docId) {
        Text nameText = new Text(deviceName);
        nameText.setFont(Font.font("Segoe UI", 20));
        nameText.setFill(Color.LAVENDER);

        Text vendorText = new Text("Vendor: " + vendorName);
        vendorText.setFont(Font.font("Segoe UI", 16));
        vendorText.setFill(Color.WHITE);

        Text statusText = new Text("Status: " + status);
        statusText.setFont(Font.font("Segoe UI", 16));
        statusText.setFill(status.equalsIgnoreCase("Accepted") ? Color.LIMEGREEN :
                           status.equalsIgnoreCase("Rejected") ? Color.RED :
                           Color.ORANGERED);

        Text rentalDaysText = new Text("Rental Days: " + rentalDays);
        rentalDaysText.setFont(Font.font("Segoe UI", 16));
        rentalDaysText.setFill(Color.LIGHTGRAY);

        Text amountText = new Text("Amount: " + chargerPrice);
        amountText.setFont(Font.font("Segoe UI", 16));
        amountText.setFill(Color.LIGHTGRAY);

      /*   Text durationText = new Text("From " + startDate + " to " + endDate);
        durationText.setFont(Font.font("Segoe UI", 14));
        durationText.setFill(Color.DARKGRAY); */

        Button deleteBtn = new Button("🗑 Delete");
        deleteBtn.setFont(Font.font(14));
        deleteBtn.setStyle("-fx-background-color: #ff4d4d; -fx-text-fill: white; -fx-background-radius: 10;");
        deleteBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this order?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText("Delete Confirmation");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    Firestore db = FirestoreClient.getFirestore();
                    db.collection("rent_orders").document(docId).delete().addListener(() -> {
                        System.out.println("✅ Order deleted successfully.");
                        Platform.runLater(() -> {
                            ordersBox.getChildren().clear();
                            loadOrdersFromFirestore();
                        });
                    }, Runnable::run);
                }
            });
        });

        VBox orderCard = new VBox(10, nameText, vendorText, statusText, rentalDaysText, amountText, deleteBtn);
        orderCard.setPadding(new Insets(20));
        orderCard.setStyle(
                "-fx-background-color: linear-gradient(to right, #2c2c2c, #3f007f); " +
                "-fx-background-radius: 16; " +
                "-fx-border-color: #8A2BE2; " +
                "-fx-border-radius: 16;"
        );
        orderCard.setEffect(new DropShadow(10, Color.web("#6A0DAD")));
        return orderCard;
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", 18));
        button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 20;");
        return button;
    }
}
