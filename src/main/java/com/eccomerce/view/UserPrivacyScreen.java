package com.eccomerce.view;

import com.eccomerce.controller.Navigator;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class UserPrivacyScreen {

    public Node getView() {
        DropShadow glow = new DropShadow(10, Color.web("#6A0DAD"));

        Text title = new Text("🔐 User Privacy Policy");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 28));
        title.setFill(Color.web("#DA70D6"));
        title.setEffect(glow);

        VBox titlevb = new VBox(title);
        titlevb.setPadding(new Insets(10));
        titlevb.setAlignment(Pos.CENTER);

        Text introLine = new Text("Please read and understand the rules outlined below carefully.");
        introLine.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        introLine.setFill(Color.LAVENDER);
        introLine.setTextAlignment(TextAlignment.CENTER);

        Text descriptionText = new Text(
            "We respect your right to privacy and are committed to protecting your personal information. " +
            "Below is a detailed summary of how RentTech handles your data to ensure transparency and trust."
        );
        descriptionText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        descriptionText.setFill(Color.LAVENDER);
        descriptionText.setWrappingWidth(580);
        descriptionText.setTextAlignment(TextAlignment.CENTER);

        VBox infoBox = new VBox(15,
            createPolicyPoint("Data Collection:", 
                "Your name, email, and phone number are collected during sign-up. This allows us to create your account, personalize your experience, and send you important updates."),
            createPolicyPoint("Privacy Commitment:", 
                "Your rental activity, preferences, and feedback are securely stored. Only authorized systems can access this data to improve your experience."),
            createPolicyPoint("Sharing Consent:", 
                "We will never sell or share your data without consent. Only trusted payment partners may receive limited data for processing transactions."),
            createPolicyPoint("User Rights:", 
                "You have full control of your data. You can view, update, or permanently delete your account and personal information anytime."),
            createPolicyPoint("Transaction Security:", 
                "We use encrypted payment gateways to protect all transactions. Your financial details are never visible to vendors or third parties.")
        );
        infoBox.setAlignment(Pos.CENTER);

        Button backBtn = new Button(" Back ");
        backBtn.setFont(Font.font("Arial", 25));
        backBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #6A0DAD, #8A2BE2); " +
            "-fx-text-fill: white; -fx-background-radius: 8;"
        );
        backBtn.setMaxWidth(180);
        backBtn.setOnAction(event->{
            Navigator.navigateBack();
        });

        VBox cardBox = new VBox(20, introLine, descriptionText, infoBox);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new Insets(20));
        cardBox.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #1c1c1c, #2f0854); " +
            "-fx-background-radius: 16; " +
            "-fx-border-color: #6A0DAD; " +
            "-fx-border-radius: 16;"
        );
        cardBox.setEffect(new DropShadow(12, Color.web("#8A2BE2")));

        VBox container = new VBox(20, titlevb, cardBox, backBtn);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: black;");

        return container;
    }

    private VBox createPolicyPoint(String heading, String description) {
        Text headingText = new Text(heading);
        headingText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        headingText.setFill(Color.web("#DA70D6"));

        Text descText = new Text(description);
        descText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        descText.setFill(Color.LAVENDER);
        descText.setWrappingWidth(520);
        descText.setTextAlignment(TextAlignment.CENTER);

        VBox box = new VBox(4, headingText, descText);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
