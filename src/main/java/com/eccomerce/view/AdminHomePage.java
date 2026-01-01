package com.eccomerce.view;

import com.eccomerce.controller.Navigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminHomePage {

    public Node getView() {
        // Sidebar
        VBox sidebar = new VBox(18);
        sidebar.setPadding(new Insets(30));
        sidebar.setStyle("-fx-background-color: #0e0e0e;");
        sidebar.setPrefWidth(220);

        Label title = new Label("RENTTECH");
        title.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 26));
        title.setTextFill(Color.web("#bb86fc"));
        title.setPadding(new Insets(0, 0, 20, 0));

        Button termsBtn = createTextIconButton("📄  Profile");
        termsBtn.setOnAction(event -> Navigator.navigateTo("shopprofile"));

        Button aboutBtn = createTextIconButton("👥 About Us");
        aboutBtn.setOnAction(event -> Navigator.navigateTo("aboutadmin"));

        Button profileBtn = createTextIconButton("👤 Terms & Conditions");
        profileBtn.setOnAction(event -> Navigator.navigateTo("adminterms"));

        Button logoutBtn = createTextIconButton("🔌 Privacy Policy");
        logoutBtn.setOnAction(event -> Navigator.navigateTo("adminprivacy"));
       

        Button addProduct = createTextIconButton("➕ Add Products");
        addProduct.setOnAction(event -> Navigator.navigateTo("addproduct"));

        Button orderBtn = createTextIconButton("🧾 Order Requests");
        orderBtn.setOnAction(event -> Navigator.navigateTo("orderaccept"));


        Button stockGraphBtn = createTextIconButton("📈 Stock Graph");
         // ✅ Create it here, only once

        Button privacyBtn = createTextIconButton("🔒 Log Out");
        privacyBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Logout Confirmation");
            alert.setHeaderText("Logout from RentTech?");
            alert.setContentText("Are you sure you want to logout and return to the login screen?");

            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.setStyle("""
                -fx-background-color: linear-gradient(to bottom right, #1a1a1d, #2e1437);
                -fx-border-color: #B982FF;
                -fx-border-radius: 10;
                -fx-background-radius: 10;
                -fx-font-family: 'Segoe UI';
            """);

            dialogPane.lookup(".header-panel .label").setStyle("""
                -fx-text-fill: #B982FF;
                -fx-font-size: 16px;
                -fx-font-weight: bold;
            """);

            dialogPane.lookup(".content.label").setStyle("""
                -fx-text-fill: #E0E0E0;
                -fx-font-size: 14px;
            """);

            ButtonType yesButton = new ButtonType("✔ Yes, Logout", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButton = new ButtonType("✖ Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(yesButton, cancelButton);
            alert.setGraphic(null);

            alert.showAndWait().ifPresent(response -> {
                if (response == yesButton) {
                    Navigator.navigateTo("login");
                }
            });
        });

        // ✅ Add everything at once
        sidebar.getChildren().addAll(
            title, termsBtn, aboutBtn, profileBtn,
            logoutBtn, addProduct,orderBtn, stockGraphBtn, privacyBtn
        );

        // Center content
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));
        centerBox.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #2a003f, #000000);");

        Image adminImage = new Image("Assets\\images\\boy2.png", 460, 460, true, true);
        ImageView imageView = new ImageView(adminImage);

        Label welcomeText = new Label("Welcome to Vendor Page");
        welcomeText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        welcomeText.setTextFill(Color.web("#ffffff"));

        centerBox.getChildren().addAll(imageView, welcomeText);

        // Full layout
        BorderPane layout = new BorderPane();
        layout.setLeft(sidebar);
        layout.setCenter(centerBox);

        // ✅ Show graph on click
        stockGraphBtn.setOnAction(event -> {
            Navigator.navigateTo("stockgraph");
           /*  Node graphView = new StockGraphView().getView();
            layout.setCenter(graphView); */
        });

        return layout;
    }

    private Button createTextIconButton(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Segoe UI", 15));
        button.setTextFill(Color.web("#ffffff"));
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-alignment: CENTER_LEFT;" +
                "-fx-pref-width: 200;" +
                "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: #6a0dad;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;"
        ));

        return button;
    }
}
