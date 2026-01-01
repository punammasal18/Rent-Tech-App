package com.eccomerce.view;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.Model.Productdetail;
import com.eccomerce.Model.UserRent;
import com.eccomerce.controller.Navigator;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.HashMap;
import java.util.Map;

public class RentScreen {
    private final Productdetail product;
    
   
    public RentScreen(Productdetail product) {
        this.product = product;
    }
     public RentScreen(String category, String model, String anotherField) {
     this.product=new Productdetail();
    }

    public Node getView() {
        Text title = new Text("\uD83D\uDD0C Rent " + product.getChargerModel());
        title.setFont(Font.font("Poppins", FontWeight.EXTRA_BOLD, 32));
        title.setFill(Color.web("#ffffff"));
        title.setEffect(new DropShadow(8, Color.web("#9D4EDD")));

        ImageView chargerImg = new ImageView();
        try {
            if (product.getChargerImageUrl() != null && !product.getChargerImageUrl().isEmpty()) {
                chargerImg.setImage(new Image(product.getChargerImageUrl()));
            }
        } catch (Exception e) {
            System.out.println("Failed to load image: " + e.getMessage());
        }

        chargerImg.setFitWidth(140);
        chargerImg.setFitHeight(140);
        chargerImg.setSmooth(true);

        Text accessoryText = new Text("Accessory: " + product.getBrand() + " Charger");
        Text modelText = new Text("Model Name: " + product.getChargerModel());
        Text priceText = new Text("Price: ₹" + product.getChargerPrice() );

        accessoryText.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));
        modelText.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));
        priceText.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));

        accessoryText.setFill(Color.web("#E0E0E0"));
        modelText.setFill(Color.web("#CCCCFF"));
        priceText.setFill(Color.web("#BAA0F2"));

        VBox chargerInfoBox = new VBox(10, accessoryText, modelText, priceText);
        chargerInfoBox.setAlignment(Pos.CENTER_LEFT);

        HBox topBox = new HBox(30, chargerImg, chargerInfoBox);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(20));
        topBox.setStyle("-fx-background-color: #1f1f2e; -fx-background-radius: 12;");

        TextField nameField = createTextField("Enter your name");
        TextField mobileField = createTextField("Enter your mobile number");
        TextField rentalDayField = createTextField("Enter rental days");
        

        VBox inputBox = new VBox(14, nameField, mobileField, rentalDayField);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.setPadding(new Insets(25));
        inputBox.setStyle("-fx-background-color: #292943; -fx-background-radius: 16;");

        Button confirmBtn = new Button("\u2705 Confirm Rent");
        Button cancelBtn = new Button("\u2716 Back To Home");

        styleActionButton(confirmBtn, "#7C3AED");
        styleActionButton(cancelBtn, "#1DE148");
cancelBtn.setOnAction(e->{
          Navigator.navigateTo("home");
         /*  Navigator.navigateToDetailWithCategoryAndBrand(this.category, brandName); */
});
          

       

     confirmBtn.setOnAction(e -> {
    String name = nameField.getText().trim();
    String phone = mobileField.getText().trim();
    String rentalDays = rentalDayField.getText().trim();

    if (name.isEmpty() || phone.isEmpty() || rentalDays.isEmpty()) {
        showAlert(Alert.AlertType.ERROR, "Validation Error", "Name, Mobile, and Rental Days are required.");
        return;
    }

    // Check if rentalDays is a number
    int days;
    try {
        days = Integer.parseInt(rentalDays);
        if (days <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Rental days must be greater than 0.");
            return;
        }
    } catch (NumberFormatException ex) {
        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Rental days must be a valid number.");
        return;
    }

    // Continue as before
    UserRent rent = new UserRent(name, "unknown@email.com", phone);

    Map<String, Object> rentMap = new HashMap<>();
    rentMap.put("userName", rent.getUserName());
    rentMap.put("userEmail", rent.getUserEmail());
    rentMap.put("userNum", rent.getUserNum());
    rentMap.put("location", rent.getLocation());
    rentMap.put("modelName", product.getChargerModel());
    rentMap.put("brand", product.getBrand());
    rentMap.put("rentalDays", days);  // now a valid integer
    rentMap.put("timestamp", System.currentTimeMillis());
    rentMap.put("chargerImg", product.getChargerImageUrl());
    rentMap.put("status", "pending");

    try {
        Firestore db = FirestoreClient.getFirestore();

        // Save to "rentals"
       // Save to "rentals" and get the generated rentalDocId
DocumentReference rentalDocRef = db.collection("rentals").document();
String rentalDocId = rentalDocRef.getId();
rentalDocRef.set(rentMap).get();  // Save rental data

// Save to "rent_orders" with rentalId
Map<String, Object> orderData = new HashMap<>();
orderData.put("userId", LoggedInUserHolder.getUser().getUserId());
orderData.put("model", product.getChargerModel());
orderData.put("vendorName", product.getVendorName());
orderData.put("deviceImageUrl", product.getChargerImageUrl());
orderData.put("rentalDays", rentalDays);

long startMillis = System.currentTimeMillis();
long endMillis = startMillis + (days * 24L * 60 * 60 * 1000);

orderData.put("rentalStart", startMillis);
orderData.put("rentalEnd", endMillis);
orderData.put("chargerPrice", product.getChargerPrice());
orderData.put("status", "Pending");
orderData.put("rentalId", rentalDocId); // ✅ CRITICAL: links rent_orders to rentals

db.collection("rent_orders").add(orderData).get();  // Save order

        showAlert(Alert.AlertType.INFORMATION, "Success", "Rent confirmed and order created.");

        // Clear fields
        nameField.clear();
        mobileField.clear();
        rentalDayField.clear();
     
    } catch (Exception ex) {
        ex.printStackTrace();
        showAlert(Alert.AlertType.ERROR, "Error", "Failed to save rent.");
    }
});


        HBox buttonBox = new HBox(20, confirmBtn, cancelBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(35, title, topBox, inputBox, buttonBox);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0f1e, #1e1e2f);");

        return layout;
    }

    private TextField createTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        field.setStyle("-fx-background-color: #1f1f2e;" +
                "-fx-text-fill: #EDEDED;" +
                "-fx-prompt-text-fill: #888;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #7C3AED;" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 10;");
        field.setMaxWidth(320);
        field.setPadding(new Insets(8));
        return field;
    }

    private void styleActionButton(Button btn, String color) {
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        btn.setPrefWidth(200);
        btn.setPrefHeight(40);
        btn.setStyle("-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 4, 0.5, 0, 2);");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
