package com.eccomerce.view;



import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.Model.UserDetails;
import com.eccomerce.controller.Navigator;
import com.eccomerce.controller.Storageprofile;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Label;

public class Profilepage {

    private ImageView profilePic = new ImageView();
    private final String role = "customer";
    private final String userId = "user001";

    public Node getView() {
        DropShadow glow = new DropShadow(12, Color.web("#8A2BE2"));

        profilePic.setFitHeight(100);
        profilePic.setFitWidth(100);
        profilePic.setPreserveRatio(true);
        Circle clip = new Circle(50, 50, 50);
        profilePic.setClip(clip);
        profilePic.setEffect(glow);

        Platform.runLater(() -> Storageprofile.updateProfileImage(profilePic, role, userId));

        Label greeting = new Label("  Hello,");
        greeting.setTextFill(Color.RED);
        greeting.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Label name = new Label("  Kajal Ghule");
        name.setTextFill(Color.WHITE);
        name.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        UserDetails currentUser = LoggedInUserHolder.getUser();
        if (currentUser != null && currentUser.getUserName() != null) {
            String username = currentUser.getUserName();
            Platform.runLater(() -> name.setText("Welcome, " + username));
            System.out.println("userName: " + username);
        } else {
            Platform.runLater(() -> name.setText("Welcome, Guest"));
        }

        VBox profileInfo = new VBox(4, greeting, name);
        profileInfo.setAlignment(Pos.CENTER_LEFT);

        HBox profileSection = new HBox(20, profilePic, profileInfo);
        profileSection.setAlignment(Pos.CENTER_LEFT);

        VBox optionList = new VBox(15);
        optionList.setPadding(new Insets(20));

        Button editProfileBtn = createOptionButton("📌 Edit Profile");
        editProfileBtn.setOnAction(event -> showBottomPopup());

        Button termsBtn = createOptionButton("🎁 Terms And Conditions");
        termsBtn.setOnAction(event -> Navigator.navigateTo("userterms"));

        Button passwordBtn = createOptionButton("🔐 Change Password");
        passwordBtn.setOnAction(event -> Navigator.navigateTo("changepassword"));

        Button privacyBtn = createOptionButton("📃 Privacy Policy");
        privacyBtn.setOnAction(event -> Navigator.navigateTo("userprivacy"));

        Button aboutBtn = createOptionButton("🚪 About Us");
        aboutBtn.setOnAction(event -> Navigator.navigateTo("aboutadmin"));

        optionList.getChildren().addAll(editProfileBtn, termsBtn, passwordBtn, privacyBtn, aboutBtn);

        Button backButton = createPurpleButton("Back");
        backButton.setPrefSize(150, 40);
        backButton.setOnAction(e -> Navigator.navigateBack());

        VBox contentBox = new VBox(30, profileSection, optionList, backButton);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(30));
        contentBox.setMaxWidth(520);
        contentBox.setStyle(
            "-fx-background-color: rgba(20, 20, 20, 0.85);" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, #8A2BE2, 20, 0.4, 0, 0);"
        );

        StackPane root = new StackPane(contentBox);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1A0033, #33004D);");

        return root;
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

        // ✅ Popup dismiss logic added here
        choosePhotoBtn.setOnAction(e -> {
            Storageprofile.handleChoosePhoto(role, userId);
            Platform.runLater(() -> {
                Storageprofile.updateProfileImage(profilePic, role, userId);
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

    private Button createOptionButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle(
            "-fx-background-color: #1f1f1f;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 14 20 14 20;"
        );
        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: #2f2f2f;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 14 20 14 20;"
        ));
        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: #1f1f1f;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 14 20 14 20;"
        ));
        return button;
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", 18));
        button.setStyle(
            "-fx-background-color: #6A0DAD;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 20;"
        );
        return button;
    }
}