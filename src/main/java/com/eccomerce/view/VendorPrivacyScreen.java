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

public class VendorPrivacyScreen {

    public Node getView() {
        DropShadow glow = new DropShadow(10, Color.web("#6A0DAD"));

        Text title = new Text("📄  Privacy Policy");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.web("#DA70D6"));
        title.setEffect(glow);

        Text introLine = new Text("Please read and understand the merchant policies outlined below.");
        introLine.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        introLine.setFill(Color.LAVENDER);
        introLine.setTextAlignment(TextAlignment.CENTER);

        Text descriptionText = new Text(
            "RentTech is committed to maintaining transparency, professionalism, and secure handling of vendor data. " +
            "All listed chargers and earnings information are protected under the following guidelines."
        );
        descriptionText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        descriptionText.setFill(Color.LAVENDER);
        descriptionText.setWrappingWidth(580);
        descriptionText.setTextAlignment(TextAlignment.CENTER);

        VBox infoBox = new VBox(15,
            createPolicyPoint("Business Data:",
                "We collect registration ID, business name, and location for verification. This helps establish vendor trust and accountability."),
            createPolicyPoint("Inventory Logging:",
                "All rental transactions and charger availability are tracked securely to protect against misuse or loss."),
            createPolicyPoint("Earnings Protection:",
                "Your earnings are processed via secure gateways, with detailed monthly breakdowns accessible in your vendor dashboard."),
            createPolicyPoint("Listing Accuracy:",
                "You are responsible for providing correct charger specifications. Misleading data may result in penalties or removal."),
            createPolicyPoint("Dispute Handling:",
                "Our support team manages conflicts fairly and quickly. Repeated violations may lead to account suspension.")
        );
        infoBox.setAlignment(Pos.CENTER);

        Button backBtn = new Button(" Back");
        backBtn.setFont(Font.font("Arial", 19));
        backBtn.setMaxWidth(140);
        backBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #6A0DAD, #8A2BE2); " +
            "-fx-text-fill: white; -fx-background-radius: 8;"
        );
        backBtn.setOnAction(event->{
            Navigator.navigateBack();
        });

        VBox cardBox = new VBox(20, introLine, descriptionText, infoBox);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new Insets(30));
        cardBox.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #1c1c1c, #240e39ff); " +
            "-fx-background-radius: 16; " +
            "-fx-border-color: #2f0f46ff; " +
            "-fx-border-radius: 16;"
        );
        cardBox.setEffect(new DropShadow(12, Color.web("#31164aff")));

        VBox container = new VBox(30, title, cardBox, backBtn);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));
        container.setStyle("-fx-background-color: black;");

        return container;
    }

    private VBox createPolicyPoint(String heading, String description) {
        Text headingText = new Text(heading);
        headingText.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        headingText.setFill(Color.web("#DA70D6"));

        Text descText = new Text(description);
        descText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        descText.setFill(Color.LAVENDER);
        descText.setWrappingWidth(520);
        descText.setTextAlignment(TextAlignment.CENTER);

        VBox box = new VBox(4, headingText, descText);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
