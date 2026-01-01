package com.eccomerce.view;

import com.eccomerce.controller.Navigator;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;


public class ConfirmRentPage  {


    public Node getView() {
        // Root StackPane
        StackPane root = new StackPane();

        // Set background image without blur
        BackgroundImage bgImage = new BackgroundImage(
                new Image("Assets\\images\\girl.png", true),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, false, true)
        );
        root.setBackground(new Background(bgImage));

        // VBox for confirmation dialog
        VBox dialogBox = new VBox(15);
        dialogBox.setPadding(new Insets(20));
        dialogBox.setAlignment(Pos.CENTER_LEFT);
        dialogBox.setMaxWidth(500);
        dialogBox.setMaxHeight(300);
        dialogBox.setStyle("-fx-background-color: #000000; -fx-background-radius: 10; -fx-border-color: #a855f7; -fx-border-radius: 10;");

        // Heading
        Label heading = new Label("Confirm Rent");
        heading.setFont(Font.font("Arial", 18));
        heading.setTextFill(Color.WHITE);
        heading.setAlignment(Pos.CENTER);

        // Info Labels
        Label accessory = new Label("Accessory: Dell Charger");
        Label price = new Label("Price: Laptop charger price");
        Label days = new Label("Rental Days: 5");
        Label location = new Label("Location: Pune");

        for (Label label : new Label[]{accessory, price, days, location}) {
            label.setTextFill(Color.WHITE);
            label.setFont(Font.font("Arial", 14));
        }

        // Button HBox
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button cancelButton = new Button("Cancel");
         cancelButton.setStyle("-fx-background-color: #8b5cf6; -fx-text-fill: white; -fx-background-radius: 10;");
        cancelButton.setPrefWidth(100);
        cancelButton.setOnAction(e->{
            Navigator.navigateBack();
        });

        Button payButton = new Button("Pay");
        payButton.setStyle("-fx-background-color: #a855f7; -fx-text-fill: white; -fx-background-radius: 10;");
        payButton.setPrefWidth(100);
        payButton.setOnAction(e->{
            Navigator.navigateTo("pay");
        });

        buttonBox.getChildren().addAll(cancelButton, payButton);

        // Add all to VBox
        VBox innerBox = new VBox(10, accessory, price, days, location, buttonBox);
        innerBox.setAlignment(Pos.CENTER_LEFT);
        dialogBox.getChildren().addAll(heading, innerBox);

        root.getChildren().add(dialogBox);
        StackPane.setAlignment(dialogBox, Pos.CENTER);

       return root;
    }

  
}
