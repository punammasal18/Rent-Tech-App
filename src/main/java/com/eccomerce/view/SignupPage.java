package com.eccomerce.view;

import com.eccomerce.Configuration.FirebaseInitializer;
import com.eccomerce.Model.UserDetails;
import com.eccomerce.controller.Navigator;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class SignupPage {

    public Node getView() {
        // === Root Pane with Gradient Background ===
        StackPane root = new StackPane();
        Region gradientBg = new Region();
        gradientBg.setStyle("""
            -fx-background-color: linear-gradient(to bottom right, #2b0057, #000000);
        """);
        gradientBg.prefWidthProperty().bind(root.widthProperty());
        gradientBg.prefHeightProperty().bind(root.heightProperty());

        // === Title ===
        Label title = new Label("Create Your Account");
        title.setFont(Font.font("Segoe UI Semibold", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#D0A2F7"));
        title.setStyle("-fx-effect: dropshadow(two-pass-box, rgba(0,0,0,0.7), 3, 0, 0, 1);");

        // === Status Message ===
        Label statusLabel = new Label();
        statusLabel.setFont(Font.font("Segoe UI", 15));
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        // === Form Fields ===
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Customer", "Vendor");
        roleBox.setPromptText("Select Role");
        roleBox.setPrefHeight(45);
        styleInput(roleBox);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        styleInput(nameField);

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        styleInput(emailField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        styleInput(passwordField);

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        styleInput(confirmPasswordField);

        // === Register Button ===
        Button registerBtn = new Button("Register");
        stylePrimaryButton(registerBtn);
        registerBtn.setPrefHeight(45);
        registerBtn.setPrefWidth(240);

        registerBtn.setOnAction(event -> {
            String name = nameField.getText().trim();
            String role = roleBox.getValue();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPass = confirmPasswordField.getText();

            if (name.isEmpty() || role == null || email.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
                statusLabel.setText("❌ Please fill all fields.");
                return;
            }

            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                statusLabel.setText("❌ Invalid email format.");
                return;
            }

            if (password.length() < 6) {
                statusLabel.setText("❌ Password must be at least 6 characters.");
                return;
            }

            if (!password.equals(confirmPass)) {
                statusLabel.setText("❌ Passwords do not match.");
                return;
            }

            try {
                UserDetails user = new UserDetails();
                user.setUserEmail(email);
                user.setUserPassword(password);
                user.setUserRole(role);
                user.setUserName(name);

                FirebaseInitializer.initialize();
                Firestore db = FirestoreClient.getFirestore();
                db.collection("userData").document(email).set(user).get();

                roleBox.setValue(null);
                nameField.clear();
                emailField.clear();
                passwordField.clear();
                confirmPasswordField.clear();

                statusLabel.setText("✅ Registered Successfully!");
                statusLabel.setStyle("-fx-text-fill: #3CE68B; -fx-font-weight: bold;");

                PauseTransition delay = new PauseTransition(Duration.seconds(2));
                delay.setOnFinished(e -> Navigator.navigateBack());
                delay.play();

            } catch (Exception e) {
                e.printStackTrace();
                statusLabel.setText("❌ Registration Failed");
                statusLabel.setStyle("-fx-text-fill: #ff4c4c; -fx-font-weight: bold;");
            }
        });

        // === Back Button ===
        Button backButton = new Button("← Back");
        styleSecondaryButton(backButton);
        backButton.setPrefWidth(100);
        backButton.setOnAction(e -> Navigator.navigateBack());

        // === Form Layout ===
        VBox formBox = new VBox(16,
                title, roleBox, nameField, emailField,
                passwordField, confirmPasswordField,
                registerBtn, backButton, statusLabel
        );
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(40));
        formBox.setMaxWidth(450);
        formBox.setStyle("-fx-background-color: rgba(0,0,0,0.75); -fx-background-radius: 20;");
        formBox.setEffect(new DropShadow(15, Color.web("#a855f7", 0.3)));

        StackPane centerPane = new StackPane(formBox);
        centerPane.setAlignment(Pos.CENTER);
        centerPane.setPadding(new Insets(40));

        root.getChildren().addAll(gradientBg, centerPane);
        return root;
    }

    private void styleInput(Control input) {
        input.setStyle("""
            -fx-background-color: #1a1a1a;
            -fx-text-fill: white;
            -fx-prompt-text-fill: #aaaaaa;
            -fx-border-color: #B982FF;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-font-size: 15px;
            -fx-padding: 8;
        """);
        input.setMaxWidth(320);
    }

    private void stylePrimaryButton(Button btn) {
        btn.setStyle("""
            -fx-background-color: linear-gradient(to right, #8A2BE2, #B982FF);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-font-size: 15px;
            -fx-background-radius: 12;
        """);
        btn.setOnMouseEntered(e -> btn.setStyle("""
            -fx-background-color: #A64AC9;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-font-size: 15px;
            -fx-background-radius: 12;
        """));
        btn.setOnMouseExited(e -> btn.setStyle("""
            -fx-background-color: linear-gradient(to right, #8A2BE2, #B982FF);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-font-size: 15px;
            -fx-background-radius: 12;
        """));
    }

    private void styleSecondaryButton(Button btn) {
        btn.setStyle("""
            -fx-background-color: transparent;
            -fx-border-color: #a855f7;
            -fx-text-fill: #a855f7;
            -fx-font-weight: bold;
            -fx-font-size: 14px;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
            -fx-padding: 6 12 6 12;
        """);
        btn.setOnMouseEntered(e -> btn.setStyle("""
            -fx-background-color: #a855f7;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-font-size: 14px;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
        """));
        btn.setOnMouseExited(e -> btn.setStyle("""
            -fx-background-color: transparent;
            -fx-border-color: #a855f7;
            -fx-text-fill: #a855f7;
            -fx-font-weight: bold;
            -fx-font-size: 14px;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
            -fx-padding: 6 12 6 12;
        """));
    }
}
