package com.eccomerce.controller;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

public class ForgotPasswordPage {

    public Node getView() {
        // === Background Image ===
        Image bgImage = new Image(getClass().getResource("/Assets/images/girl.png").toExternalForm());
        ImageView bgView = new ImageView(bgImage);
        bgView.setFitWidth(1000);
        bgView.setFitHeight(700);
        bgView.setPreserveRatio(false);
        bgView.setOpacity(0.3);

        Label title = new Label("🔒 Reset Your Password");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        styleField(emailField);

        HBox newPasswordBox = createPasswordInput("New Password");
        HBox confirmPasswordBox = createPasswordInput("Confirm New Password");

        Label statusLabel = new Label();
        statusLabel.setFont(Font.font("Calibri", 16));
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        Button resetBtn = createPurpleButton("Submit");
        resetBtn.setOnAction(event -> {
            String email = emailField.getText().trim();
            String newPass = extractPassword(newPasswordBox);
            String confirmPass = extractPassword(confirmPasswordBox);

            if (email.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                statusLabel.setText("All fields are required.");
                statusLabel.setStyle("-fx-text-fill: orange;");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                statusLabel.setText("Passwords do not match.");
                statusLabel.setStyle("-fx-text-fill: orange;");
                return;
            }

            try {
                Firestore db = FirestoreClient.getFirestore();
                DocumentReference docRef = db.collection("userData").document(email);

                ApiFuture<DocumentSnapshot> future = docRef.get();
                DocumentSnapshot snapshot = future.get();

                if (snapshot.exists()) {
                    docRef.update("userPassword", newPass);
                    statusLabel.setStyle("-fx-text-fill: green;");
                    statusLabel.setText("✅ Password updated successfully.");

                    emailField.clear();
                    clearPasswordBox(newPasswordBox);
                    clearPasswordBox(confirmPasswordBox);
                } else {
                    statusLabel.setStyle("-fx-text-fill: red;");
                    statusLabel.setText("❌ Email not found.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("❌ Failed to update password.");
            }
        });

        Button backBtn = createPurpleButton("← Back");
        backBtn.setFont(Font.font("Arial", 14));
        backBtn.setOnAction(e -> Navigator.navigateTo("login"));

        VBox formBox = new VBox(20, title, emailField, newPasswordBox, confirmPasswordBox, resetBtn, backBtn, statusLabel);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(35));
        formBox.setMaxWidth(450);
        formBox.setStyle("-fx-background-color: rgba(18,18,18,0.85); -fx-background-radius: 8;");

        StackPane centerPane = new StackPane(formBox);
        centerPane.setAlignment(Pos.CENTER);
        centerPane.setPadding(new Insets(40));

        StackPane root = new StackPane(bgView, centerPane);
        root.setStyle("-fx-background-color: black;");
        return root;
    }

    private void styleField(TextField field) {
        field.setStyle("-fx-background-color: white;" +
                "-fx-text-fill: black;" +
                "-fx-prompt-text-fill: #aaaaaa;" +
                "-fx-font-size: 14px;" +
                "-fx-background-radius: 4;" +
                "-fx-border-radius: 4;" +
                "-fx-border-color: #ccc;" +
                "-fx-padding: 10;");
        field.setPrefSize(320, 45);
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", 16));
        button.setPrefSize(200, 45);
        button.setStyle("-fx-background-color: #6A0DAD;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 4;" +
                "-fx-border-radius: 4;");
        return button;
    }

    private HBox createPasswordInput(String promptText) {
        PasswordField masked = new PasswordField();
        masked.setPromptText(promptText);
        styleField(masked);

        TextField visible = new TextField();
        visible.setPromptText(promptText);
        styleField(visible);
        visible.setVisible(false);
        visible.setManaged(false);

        masked.textProperty().bindBidirectional(visible.textProperty());

        Button toggleBtn = new Button("👁");
        toggleBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #6A0DAD; -fx-font-size: 14px;");
        toggleBtn.setFocusTraversable(false);
        toggleBtn.setOnAction(e -> {
            boolean show = visible.isVisible();
            visible.setVisible(!show);
            visible.setManaged(!show);
            masked.setVisible(show);
            masked.setManaged(show);
            toggleBtn.setText(show ? "👁" : "🙈");
        });

        StackPane fieldStack = new StackPane(masked, visible);
        fieldStack.setPrefSize(320, 45);

        HBox container = new HBox(fieldStack, toggleBtn);
        container.setSpacing(15);
        container.setAlignment(Pos.CENTER_LEFT);
        return container;
    }

    private String extractPassword(HBox box) {
        Node node = box.getChildren().get(0); // StackPane
        if (node instanceof StackPane) {
            for (Node child : ((StackPane) node).getChildren()) {
                if (child.isVisible() && child instanceof TextInputControl) {
                    return ((TextInputControl) child).getText().trim();
                }
            }
        }
        return "";
    }

    private void clearPasswordBox(HBox box) {
        Node node = box.getChildren().get(0); // StackPane
        if (node instanceof StackPane) {
            for (Node child : ((StackPane) node).getChildren()) {
                if (child instanceof TextInputControl) {
                    ((TextInputControl) child).clear();
                }
            }
        }
    }
}
