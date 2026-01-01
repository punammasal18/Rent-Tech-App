package com.eccomerce.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;


import java.io.File;

import com.eccomerce.controller.Navigator;

public class LaptopDetailsScreen {

    private final ImageView laptopImageView = new ImageView();
    private final ImageView chargerImageView = new ImageView();

    public Node getView() {
        // Left image
        Image girlImage = new Image("Assets\\images\\girl.png");
        ImageView girlImageView = new ImageView(girlImage);
        girlImageView.setFitWidth(350);
        girlImageView.setPreserveRatio(true);

        // Title
        Label titleLabel = new Label("Add Laptop Details");
        titleLabel.setFont(Font.font("Arial", 34));
        titleLabel.setTextFill(Color.web("#b56cff"));

        // Fields
        VBox laptopBrandField = createLabeledTextField("Category");
        VBox laptopModelField = createLabeledTextField("Brand");
        VBox chargerBrandField = createLabeledTextField("Model");
        VBox chargerModelField = createLabeledTextField("Charger Model");

        // Description
        Label descriptionLabel = new Label("Description");
        descriptionLabel.setTextFill(Color.web("#b56cff"));
        descriptionLabel.setFont(Font.font("Arial", 20));

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setStyle(
                "-fx-control-inner-background: #0d0d0d;" +
                        "-fx-background-color: #0d0d0d;" +
                        "-fx-border-color: #6a0dad;" +
                        "-fx-text-fill: #ffffff;"
        );
        descriptionArea.setFont(Font.font("Arial", 14));
        descriptionArea.setPrefHeight(80);

        // Upload buttons
        Button uploadLaptopImage = createStyledButton("Select Laptop Image");
        Button uploadChargerImage = createStyledButton("Select Charger Image");

        uploadLaptopImage.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Laptop Image");
                    File file = fileChooser.showOpenDialog(uploadLaptopImage.getScene().getWindow());
            if (file != null) {
                Image img = new Image(file.toURI().toString(), 150, 100, true, true);
                laptopImageView.setImage(img);
            }
        });

        uploadChargerImage.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Charger Image");
                    File file = fileChooser.showOpenDialog(uploadLaptopImage.getScene().getWindow());
            if (file != null) {
                Image img = new Image(file.toURI().toString(), 150, 100, true, true);
                chargerImageView.setImage(img);
            }
        });

        HBox uploadButtons = new HBox(20, uploadLaptopImage, uploadChargerImage);
        uploadButtons.setAlignment(Pos.CENTER_LEFT);

        HBox imagePreviewBox = new HBox(30, laptopImageView, chargerImageView);
        imagePreviewBox.setAlignment(Pos.CENTER_LEFT);
        imagePreviewBox.setPadding(new Insets(10));

        // Add Data Button
        Button addDataButton = createStyledButton("Add Data");
        addDataButton.setPrefWidth(200);
        HBox addDataBox = new HBox(addDataButton);
        addDataBox.setAlignment(Pos.CENTER_LEFT);
        addDataBox.setPadding(new Insets(10, 0, 0, 0));

        // Form VBox
        VBox formBox = new VBox(20,
                titleLabel,
                laptopBrandField,
                laptopModelField,
                chargerBrandField,
                chargerModelField,
                descriptionLabel,
                descriptionArea,
                uploadButtons,
                imagePreviewBox,
                addDataBox
        );
        formBox.setPadding(new Insets(40));
        formBox.setMaxWidth(500);
        formBox.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d0d0d; -fx-background-insets: 0; -fx-padding: 0;");

        HBox centerBox = new HBox(40, scrollPane, girlImageView);
        centerBox.setAlignment(Pos.TOP_LEFT);
        centerBox.setPadding(new Insets(40));
        centerBox.setStyle("-fx-background-color: #0d0d0d;");

        // Back Button
        Button backButton = createStyledButton("Back");
        backButton.setPrefWidth(120);
        HBox backButtonBox = new HBox(backButton);
        backButtonBox.setAlignment(Pos.CENTER);
        backButtonBox.setPadding(new Insets(20));
        backButton.setOnAction(e->{
            Navigator.navigateBack();
        });

        // Layout
        BorderPane root = new BorderPane();
        root.setCenter(centerBox);
        root.setBottom(backButtonBox);
        root.setStyle("-fx-background-color: #0d0d0d;");

        return root;
    }

    private VBox createLabeledTextField(String labelText) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", 16));
        label.setTextFill(Color.web("#b56cff"));

        TextField textField = new TextField();
        textField.setFont(Font.font("Arial", 14));
        textField.setStyle("-fx-background-color: #0d0d0d; -fx-border-color: #6a0dad; -fx-text-fill: #ffffff;");
        textField.setPrefHeight(40);

        return new VBox(5, label, textField);
    }

    private Button createStyledButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", 14));
        button.setStyle("-fx-background-color: #6a0dad; -fx-text-fill: white; -fx-background-radius: 10;");
        button.setPrefHeight(40);
        return button;
    }
}
