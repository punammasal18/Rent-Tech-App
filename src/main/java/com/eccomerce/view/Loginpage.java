package com.eccomerce.view;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.controller.FirestoreLoginHelper;
import com.eccomerce.controller.Navigator;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;


import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class Loginpage {

    private TextField usernameField;
    private PasswordField passwordField;
    private Label statusLabel;

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$");
    }

    public Node getView() {
        // ========== Left Section ==========
        VBox leftPane = new VBox(20);
        leftPane.setPadding(new Insets(40));
        leftPane.setStyle("-fx-background-color: #0f0f0f;");
        leftPane.setAlignment(Pos.TOP_LEFT);

        Image logoImg = new Image(getClass().getResource("/Assets/images/rent.png").toExternalForm());
        ImageView logoView = new ImageView(logoImg);
        logoView.setFitHeight(70);
        logoView.setPreserveRatio(true);

        Label appName = new Label("RentTech");
        appName.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        appName.setTextFill(Color.web("#a855f7"));

        HBox logoBox = new HBox(10, logoView, appName);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        Label subheading = new Label("Log in to your account");
        subheading.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 18));
        subheading.setTextFill(Color.WHITE);

        usernameField = new TextField();
        usernameField.setPromptText("Email");
        styleTextField(usernameField);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        styleTextField(passwordField);

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        statusLabel.setFont(Font.font("Calibri", 18));
        statusLabel.setWrapText(true);
        statusLabel.setAlignment(Pos.CENTER);

        HBox rememberForgotBox = new HBox(10);
        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setTextFill(Color.WHITE);
        Hyperlink forgotPassword = new Hyperlink("Forgot password?");
        forgotPassword.setOnAction(e -> Navigator.navigateTo("forgot"));
        forgotPassword.setTextFill(Color.LIGHTGRAY);
        rememberForgotBox.getChildren().addAll(rememberMe, forgotPassword);
        rememberForgotBox.setAlignment(Pos.CENTER_LEFT);

        Button loginButton = new Button("Customer Login");
        loginButton.setPrefHeight(45);
        styleButton(loginButton);

        loginButton.setOnAction(event -> {
            String email = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Email and password are required.");
                return;
            }
            if (!isValidEmail(email)) {
                statusLabel.setText("Please enter a valid email.");
                return;
            }

            String role = FirestoreLoginHelper.authenticateUser(email, password);
            if ("Customer".equalsIgnoreCase(role)) {
                statusLabel.setText("");
                Navigator.navigateTo("home");
                clearFields();
            } else {
                statusLabel.setText("Invalid Customer credentials.");
            }
        });

        Button vendorLogin = new Button("Vendor Login");
        vendorLogin.setPrefHeight(45);
        styleButton(vendorLogin);

        vendorLogin.setOnAction(event -> {
    String email = usernameField.getText().trim();
    String password = passwordField.getText().trim();

    if (email.isEmpty() || password.isEmpty()) {
        statusLabel.setText("Email and password are required.");
        return;
    }
    if (!isValidEmail(email)) {
        statusLabel.setText("Please enter a valid email.");
        return;
    }

    String role = FirestoreLoginHelper.authenticateUser(email, password);
    if ("Vendor".equalsIgnoreCase(role)) {
        statusLabel.setText("");

        // 🔐 Save vendor name into LoggedInUserHolder
        Firestore db = FirestoreClient.getFirestore();
        ApiFuture<DocumentSnapshot> future = db.collection("userData")
                .document(LoggedInUserHolder.getUser().getUserId()) // you saved this earlier!
                .get();

        future.addListener(() -> {
            try {
                DocumentSnapshot doc = future.get();
                if (doc.exists()) {
                    String vendorName = doc.getString("userName");
                    LoggedInUserHolder.getInstance().setVendorName(vendorName);
                    System.out.println("✅ Vendor Name Set: " + vendorName);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, Runnable::run);

        Navigator.navigateTo("adminhome");
        clearFields();
    } else {
        statusLabel.setText("Invalid Vendor credentials.");
    }
});


        HBox buttonBox = new HBox(20, loginButton, vendorLogin);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        HBox signupBox = new HBox();
        Label noAccount = new Label("Don’t have an account?");
        noAccount.setTextFill(Color.WHITE);
        Hyperlink signupLink = new Hyperlink("Sign up");
        signupLink.setOnMouseClicked(event -> Navigator.navigateTo("signup"));
        signupLink.setTextFill(Color.web("#471f6cff"));
        signupBox.getChildren().addAll(noAccount, signupLink);
        signupBox.setSpacing(5);
        signupBox.setStyle("-fx-font-size: 14px;");
        signupBox.setAlignment(Pos.CENTER_LEFT);

        leftPane.getChildren().addAll(
            logoBox, subheading,
            usernameField, passwordField,
            rememberForgotBox, buttonBox,
            signupBox, statusLabel
        );

        // ========== Right Section ==========
        Image girlImg = new Image(getClass().getResource("/Assets/images/girl.png").toExternalForm());
        ImageView girlView = new ImageView(girlImg);
        girlView.setPreserveRatio(true);
        girlView.setFitHeight(700);

        StackPane rightPane = new StackPane(girlView);
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setStyle("-fx-background-color: #0f0f0f;");
        rightPane.setPadding(new Insets(40));

        // ========== Combine Panes ==========
        HBox root = new HBox(leftPane, rightPane);
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        // Responsive behavior
        root.widthProperty().addListener((obs, oldWidth, newWidth) -> {
            if (newWidth.doubleValue() < 800) {
                rightPane.setVisible(false);
            } else {
                rightPane.setVisible(true);
            }
        });

        // Optional scroll on smaller screens
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: #000;");

        return scrollPane;
    }

    private void styleTextField(TextField field) {
        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: black;" +
            "-fx-prompt-text-fill: #aaaaaa;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 10;" +
            "-fx-border-radius: 10;" +
            "-fx-border-color: transparent;" +
            "-fx-padding: 12;"
        );

        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            field.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: black;" +
                "-fx-prompt-text-fill: #aaaaaa;" +
                "-fx-font-size: 14px;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                (newVal ? "-fx-border-color: #a855f7;" : "-fx-border-color: transparent;") +
                "-fx-border-width: 2;" +
                "-fx-padding: 12;"
            );
        });
    }

    private void styleButton(Button button) {
        button.setStyle(
            "-fx-background-color: #a855f7;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: #9333ea;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: #a855f7;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        ));
    }

    public void clearFields() {
        if (usernameField != null) usernameField.clear();
        if (passwordField != null) passwordField.clear();
        if (statusLabel != null) statusLabel.setText("");
    }
}
