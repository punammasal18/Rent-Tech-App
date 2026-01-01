package com.eccomerce.view;

import com.eccomerce.controller.Navigator;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;


public class AdminTerms  {
    public Node getView(){
        DropShadow glow = new DropShadow(15, Color.web("#6A0DAD"));

        // Title with icon
        Text title = new Text("📄  Terms & Conditions");
        title.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 34));
        title.setFill(Color.web("#DA70D6"));
        title.setEffect(glow);

        Text introLine = new Text("Welcome, Admin! Please review your operational and privacy guidelines.");
        introLine.setFont(Font.font("Admin", FontWeight.BOLD, 16));
        introLine.setFill(Color.LAVENDER);
        introLine.setTextAlignment(TextAlignment.CENTER);

        Text descriptionText = new Text(
            "RentTech values your partnership and is committed to maintaining transparency, professionalism, and secure handling of merchant data. " +
            "The following terms ensure smooth operations and mutual trust."
        );
        descriptionText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        descriptionText.setFill(Color.LAVENDER);
        descriptionText.setWrappingWidth(580);
        descriptionText.setTextAlignment(TextAlignment.CENTER);

        VBox infoBox = new VBox(20,
            createPolicyPoint("🏢 Business Verification",
                "We collect registration ID, business name, and location to verify merchant authenticity."),
            createPolicyPoint("📦 Inventory Management",
                "All rental transactions and charger availability are securely tracked to prevent misuse or loss."),
            createPolicyPoint("💰 Earnings Protection",
                "Your earnings are processed via secure gateways, with monthly breakdowns available in your dashboard."),
            createPolicyPoint("📋 Listing Accuracy",
                "Ensure charger specifications are correct. Misleading data may result in penalties or removal."),
            createPolicyPoint("⚖ Dispute Resolution",
                "Our support team resolves conflicts fairly and promptly. Repeated violations may lead to suspension."),
            createPolicyPoint("📈 Performance Monitoring",
                "Merchant performance is tracked to ensure quality service. Low ratings may affect visibility."),
            createPolicyPoint("🔐 Data Security",
                "Your business data is encrypted and protected. We never share it without your consent.")
        );
        infoBox.setAlignment(Pos.CENTER);

        // Scrollable content
        VBox scrollContent = new VBox(20, introLine, descriptionText, infoBox);
        scrollContent.setAlignment(Pos.CENTER);
        scrollContent.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(scrollContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(500);

        // Card-style container
        VBox cardBox = new VBox(20, scrollPane);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new Insets(20));
        cardBox.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #1c1c1c, #210a37ff); " +
            "-fx-background-radius: 16; " +
            "-fx-border-color: #270b3bff; " +
            "-fx-border-radius: 16;"
        );
        cardBox.setEffect(new DropShadow(12, Color.web("#2d1048ff")));

        // Back button with hover effect
        Button backBtn = new Button("Back");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        backBtn.setStyle(
            "-fx-background-color: #6A0DAD; " +
            "-fx-text-fill: white; -fx-background-radius: 10;"
        );
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(
            "-fx-background-color: #8A2BE2; -fx-text-fill: white; -fx-background-radius: 10;"
        ));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(
            "-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 10;"

        ));
        backBtn.setOnAction(event->{
            Navigator.navigateBack();
        });
        VBox container = new VBox(30, title, cardBox, backBtn);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));
        container.setStyle("-fx-background-color: black;");

        return container;
    }

    private VBox createPolicyPoint(String heading, String description) {
        Text headingText = new Text(heading);
        headingText.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        headingText.setFill(Color.web("#DA70D6"));

        Text descText = new Text(description);
        descText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        descText.setFill(Color.LAVENDER);
        descText.setWrappingWidth(520);
        descText.setTextAlignment(TextAlignment.CENTER);

        VBox box = new VBox(6, headingText, descText);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: rgba(255,255,255,0.03); -fx-background-radius: 8;");
        box.setPadding(new Insets(10));
        return box;
    }
}