package com.eccomerce.view;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.controller.Navigator;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.firebase.cloud.FirestoreClient;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class ChangePasswordPage {

    public VBox getView() {
        Label heading = new Label("Change Password");
        heading.setFont(Font.font("Verdana", 24));
        heading.setTextFill(Color.LAVENDER);
        //set text
        Label statusMessage = new Label("");
        statusMessage.setTextFill(Color.LIGHTGREEN);
        statusMessage.setFont(Font.font("Arial", 14));

        // Old Password
        PasswordField oldPasswordField = new PasswordField();
        TextField oldPasswordVisibleField = new TextField();
        oldPasswordField.setPromptText("Old Password");
        oldPasswordVisibleField.setPromptText("Old Password");
        oldPasswordVisibleField.setVisible(false);
        oldPasswordVisibleField.setManaged(false);
        bindPasswordFields(oldPasswordField, oldPasswordVisibleField);

        HBox oldPasswordBox = createPasswordFieldWithToggle(oldPasswordField, oldPasswordVisibleField);

        // New Password
        PasswordField newPasswordField = new PasswordField();
        TextField newPasswordVisibleField = new TextField();
        newPasswordField.setPromptText("New Password");
        newPasswordVisibleField.setPromptText("New Password");
        newPasswordVisibleField.setVisible(false);
        newPasswordVisibleField.setManaged(false);
        bindPasswordFields(newPasswordField, newPasswordVisibleField);

        HBox newPasswordBox = createPasswordFieldWithToggle(newPasswordField, newPasswordVisibleField);

        // Save Button
        Button saveBtn = new Button("Save");
        saveBtn.setFont(Font.font("Arial", 16));
        saveBtn.setPrefWidth(200);
        saveBtn.setPrefHeight(40);
        saveBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #6A0DAD, #8A2BE2); " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10;"
        );
        saveBtn.setEffect(new DropShadow(10, Color.web("#6A0DAD")));
      saveBtn.setOnAction(e -> {
    String oldPass = oldPasswordField.isVisible() ? oldPasswordField.getText() : oldPasswordVisibleField.getText();
    String newPass = newPasswordField.isVisible() ? newPasswordField.getText() : newPasswordVisibleField.getText();

    String userEmail = LoggedInUserHolder.getUser().getUserEmail();

    if (oldPass.isEmpty() || newPass.isEmpty()) {
        statusMessage.setText("Please fill all fields.");
        statusMessage.setTextFill(Color.RED);
        return;
    }

    Firestore db = FirestoreClient.getFirestore();

    new Thread(() -> {
        try {
            QuerySnapshot snapshot = db.collection("userData")
                                       .whereEqualTo("userEmail", userEmail)
                                       .get()
                                       .get();  // blocking call

            if (snapshot.isEmpty()) {
                javafx.application.Platform.runLater(() -> {
                    statusMessage.setText("User not found.");
                    statusMessage.setTextFill(Color.RED);
                });
                return;
            }

            DocumentSnapshot doc = snapshot.getDocuments().get(0);
            String storedPassword = doc.getString("userPassword");

            if (!oldPass.equals(storedPassword)) {
                javafx.application.Platform.runLater(() -> {
                    statusMessage.setText("Old password is incorrect.");
                    statusMessage.setTextFill(Color.RED);
                });
                return;
            }

            // Update password
            DocumentReference userRef = doc.getReference();
            userRef.update("userPassword", newPass).get();

            javafx.application.Platform.runLater(() -> {
                // ✅ Show success message
                statusMessage.setText("Password changed successfully!");
                statusMessage.setTextFill(Color.LIGHTGREEN);

                // ✅ Clear fields
                oldPasswordField.clear();
                oldPasswordVisibleField.clear();
                newPasswordField.clear();
                newPasswordVisibleField.clear();
            });

        } catch (Exception ex) {
            ex.printStackTrace();
            javafx.application.Platform.runLater(() -> {
                statusMessage.setText("Failed to change password.");
                statusMessage.setTextFill(Color.RED);
            });
        }
    }).start();
});




        // Back Button
        Button backBtn = new Button("Back");
        backBtn.setFont(Font.font("Arial", 14));
        backBtn.setPrefWidth(100);
        backBtn.setPrefHeight(35);
        backBtn.setStyle(
                "-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 8; -fx-font-weight: bold;"
        );
        backBtn.setOnAction(e -> {
            // Handle navigation back, e.g., Navigator.navigateTo("profile");
            System.out.println("Back clicked");
            Navigator.navigateBack();
        });

        VBox layout = new VBox(20, heading, oldPasswordBox, newPasswordBox, saveBtn, backBtn,statusMessage);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: black;");
        return layout;
    }

    private void stylePasswordField(TextField field) {
        field.setPrefWidth(350);
        field.setPrefHeight(45);
        field.setStyle(
                "-fx-background-color: #1E1E1E; -fx-text-fill: white; " +
                        "-fx-prompt-text-fill: gray; -fx-border-color: #8A2BE2; " +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        );
    }

    private void bindPasswordFields(TextField hidden, TextField visible) {
        visible.textProperty().bindBidirectional(hidden.textProperty());
        stylePasswordField(hidden);
        stylePasswordField(visible);
    }
/* private void showAlert(Alert.AlertType type, String message) {
    Alert alert = new Alert(type);
    alert.setTitle("Change Password");
    alert.setContentText(message);
    alert.setHeaderText(null);
    alert.showAndWait();
} */

    private HBox createPasswordFieldWithToggle(PasswordField passwordField, TextField visibleField) {
        StackPane passwordPane = new StackPane();
        passwordPane.getChildren().addAll(passwordField, visibleField);

        Button toggleBtn = new Button("👁");
        toggleBtn.setFont(Font.font(14));
        toggleBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand;");

        toggleBtn.setOnAction(e -> {
            boolean isVisible = visibleField.isVisible();
            visibleField.setVisible(!isVisible);
            visibleField.setManaged(!isVisible);
            passwordField.setVisible(isVisible);
            passwordField.setManaged(isVisible);
        });

        HBox.setMargin(toggleBtn, new Insets(0, 0, 0, 5));
        HBox box = new HBox(passwordPane, toggleBtn);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
