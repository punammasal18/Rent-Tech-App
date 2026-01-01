package com.eccomerce.view;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.Model.UserDetails;
import com.eccomerce.controller.Navigator;
import com.eccomerce.controller.Storageprofile;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Map;

public class ShopProfilePage {
    private final Label acceptedLabel = new Label("Accepted Devices - Loading...");
    private final Label rejectedLabel = new Label("Rejected Devices - Loading...");

    private final ImageView imageView = new ImageView();
    private final UserDetails currentUser = LoggedInUserHolder.getUser();
    private final String role = currentUser.getUserRole();
    private final String userId = currentUser.getUserEmail(); // Used as document ID

    private final Label nameLabel = new Label("Loading...");
    private final Label emailLabel = new Label("Loading...");

    public Node getView() {
        Label label = new Label("Profile");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        label.setStyle("-fx-text-fill: white;");
        label.setAlignment(Pos.TOP_LEFT);

        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);
        Circle clip = new Circle(50, 50, 50);
        imageView.setClip(clip);
        imageView.setEffect(new DropShadow(12, Color.web("#8A2BE2")));

        Platform.runLater(() -> {
            Storageprofile.updateProfileImage(imageView, role, userId);
            loadUserInfo();
        });

        StackPane imageContainer = new StackPane(imageView);
        imageContainer.setAlignment(Pos.CENTER);
        imageContainer.setPadding(new Insets(20));

        VBox detailsBox = new VBox(10,
            createInfoLabel("🧾", nameLabel),
            createInfoLabel("✉", emailLabel)
        );
        detailsBox.setAlignment(Pos.CENTER_LEFT);

        Button editProfileBtn = createNeonButton("Edit profile");
        editProfileBtn.setOnAction(e -> showBottomPopup());

        Button backBtn = createNeonButton("Back to Dashboard");
        backBtn.setOnAction(e -> Navigator.navigateBack());

        VBox buttonBox = new VBox(16, editProfileBtn, backBtn);

        VBox content = new VBox(25, imageContainer, detailsBox, buttonBox);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);
        content.setMaxWidth(400);
        content.setMaxHeight(600);
        content.setStyle(
            "-fx-background-color: rgba(20, 20, 20, 0.85);" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, #8A2BE2, 20, 0.4, 0, 0);"
        );

        VBox vb = new VBox(20, label, content);
        vb.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(vb);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1A0033, #33004D);");

        return root;
    }

    private void loadUserInfo() {
        Firestore db = FirestoreClient.getFirestore();
        ApiFuture<DocumentSnapshot> future = db.collection("userData").document(userId).get();
        future.addListener(() -> {
            try {
                DocumentSnapshot snapshot = future.get();
                if (snapshot.exists()) {
                    Map<String, Object> data = snapshot.getData();
                    if (data != null) {
                        String name = (String) data.getOrDefault("userName", "N/A");
                        String email = (String) data.getOrDefault("userEmail", "N/A");
                        Platform.runLater(() -> {
                            nameLabel.setText(name);
                            emailLabel.setText(email);
                            loadVendorOrderStats();
                        });
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, Runnable::run);
    }

    private void loadVendorOrderStats() {
        Firestore db = FirestoreClient.getFirestore();

        db.collection("rentals")
          .whereEqualTo("vendorEmail", userId)
          .get()
          .addListener(() -> {
              try {
                  ApiFuture<QuerySnapshot> future = db.collection("rentals")
                          .whereEqualTo("userName", userId)
                          .get();

                  int accepted = 0;
                  int rejected = 0;

                  for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                      String status = doc.getString("status");
                      if ("Accepted".equalsIgnoreCase(status)) {
                          accepted++;
                      } else if ("Rejected".equalsIgnoreCase(status)) {
                          rejected++;
                      }
                  }

                  int finalAccepted = accepted;
                  int finalRejected = rejected;

                  Platform.runLater(() -> {
                      acceptedLabel.setText("Accepted Devices - " + finalAccepted);
                      rejectedLabel.setText("Rejected Devices - " + finalRejected);
                  });

              } catch (Exception e) {
                  e.printStackTrace();
              }
          }, Runnable::run);
    }

    private void showBottomPopup() {
        StackPane popupOverlay = new StackPane();
        popupOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");
        popupOverlay.setPrefSize(1000, 700);

        VBox popupBox = new VBox(15);
        popupBox.setAlignment(Pos.CENTER_LEFT);
        popupBox.setPadding(new Insets(20));
        popupBox.setPrefWidth(400);
        popupBox.setStyle(
            "-fx-background-color: rgba(20, 20, 20, 0.92);" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, #501d7cff, 20, 0.4, 0, 0);"
        );

        Label header = new Label("Edit profile picture");
        header.setFont(Font.font("Tahoma", FontWeight.BOLD, 18));
        header.setTextFill(Color.WHITE);

        Button choosePhotoBtn = new Button("📷  Choose photo");
        choosePhotoBtn.setFont(Font.font("Tahoma", 14));
        choosePhotoBtn.setMaxWidth(Double.MAX_VALUE);
        choosePhotoBtn.setStyle(
            "-fx-background-color: #2f2f2f;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10 16 10 16;"
        );

        // ✅ Close popup after choosing photo
        choosePhotoBtn.setOnAction(e -> {
            Storageprofile.handleChoosePhoto(role, userId);
            Platform.runLater(() -> {
                Storageprofile.updateProfileImage(imageView, role, userId);
                ((StackPane) Navigator.getCurrentRoot()).getChildren().remove(popupOverlay);
            });
        });

        Button closeBtn = createPurpleButton("❌ Close");
        closeBtn.setOnAction(e -> {
            ((StackPane) Navigator.getCurrentRoot()).getChildren().remove(popupOverlay);
        });

        popupBox.getChildren().addAll(header, choosePhotoBtn, closeBtn);

        VBox bottomAligner = new VBox(popupBox);
        bottomAligner.setAlignment(Pos.BOTTOM_CENTER);
        popupOverlay.getChildren().add(bottomAligner);

        ((StackPane) Navigator.getCurrentRoot()).getChildren().add(popupOverlay);
    }

    private HBox createInfoLabel(String icon, Label dynamicText) {
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(16));
        iconLabel.setTextFill(Color.web("#D57CFF"));
        iconLabel.setAlignment(Pos.CENTER);

        dynamicText.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        dynamicText.setTextFill(Color.WHITE);

        HBox row = new HBox(10, iconLabel, dynamicText);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", 18));
        button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 20;");
        return button;
    }

    private Button createNeonButton(String title) {
        Button btn = new Button(title);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, #8A2BE2, #D57CFF);" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(three-pass-box, #8A2BE2, 10, 0.3, 0, 0);"
        );
        btn.setMinHeight(40);
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }
}