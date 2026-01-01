package com.eccomerce.view;

import com.eccomerce.controller.Firebaseuploader;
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
import javafx.stage.FileChooser;

import java.io.File;

public class VandorAddProduct {

    private ImageView laptopImageView = new ImageView();
    private ImageView chargerImageView = new ImageView();
    private File selectedLaptopImage;
    private File selectedChargerImage;

    public Node getView() {
        com.eccomerce.Configuration.FirebaseInitializer.initialize();

Image boyImage = new Image("Assets/images/leg.png"); // Use your updated anime-style image
ImageView boyImageView = new ImageView(boyImage);
boyImageView.setPreserveRatio(true);
boyImageView.setSmooth(true);
boyImageView.setCache(true);
boyImageView.setFitWidth(400);
boyImageView.setFitHeight(800); // Ensures consistent size

VBox imageContainer = new VBox(boyImageView);
imageContainer.setAlignment(Pos.CENTER);
imageContainer.setPadding(new Insets(20, 40, 20, 20)); // more breathing space
imageContainer.setStyle("-fx-background-color: transparent;");
VBox.setVgrow(imageContainer, Priority.ALWAYS);


        Label titleLabel = new Label("Add Details");
        titleLabel.setFont(Font.font("Segoe UI Semibold", 34));
        titleLabel.setTextFill(Color.web("#B982FF"));

        // Vendor fields
        VBox vendorNameField = createLabeledTextField("Vendor Name");
        VBox vendorNumField = createLabeledTextField("Phone Number");

        // Category dropdown with icon
        VBox categoryField = createCategoryField();

        VBox brandField = createLabeledTextField("Brand");
        VBox modelField = createLabeledTextField("Model");
    
        VBox chargerModelField = createLabeledTextField("Charger Model");
        VBox priceField = createLabeledTextField("Price");
        VBox chargerPrice=createLabeledTextField("Charger Price");

        // Description
        Label descriptionLabel = new Label("Description");
        descriptionLabel.setFont(Font.font("Segoe UI", 18));
        descriptionLabel.setTextFill(Color.web("#B982FF"));

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setFont(Font.font("Segoe UI", 14));
        descriptionArea.setPrefHeight(80);
        descriptionArea.setStyle("""
            -fx-control-inner-background: #1a1a1a;
            -fx-border-color: #8A2BE2;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-text-fill: white;
        """);

        // Upload buttons
        Button uploadLaptopImage = createStyledButton("Select Device Image");
        Button uploadChargerImage = createStyledButton("Select Charger Image");

        uploadLaptopImage.setOnAction(e -> {
            selectedLaptopImage = new FileChooser().showOpenDialog(null);
            if (selectedLaptopImage != null) {
                laptopImageView.setImage(new Image(selectedLaptopImage.toURI().toString(), 150, 100, true, true));
            }
        });

        uploadChargerImage.setOnAction(e -> {
            selectedChargerImage = new FileChooser().showOpenDialog(null);
            if (selectedChargerImage != null) {
                chargerImageView.setImage(new Image(selectedChargerImage.toURI().toString(), 150, 100, true, true));
            }
        });

        HBox uploadButtons = new HBox(20, uploadLaptopImage, uploadChargerImage);
        uploadButtons.setAlignment(Pos.CENTER);

        HBox imagePreviewBox = new HBox(30, laptopImageView, chargerImageView);
        imagePreviewBox.setAlignment(Pos.CENTER);
        imagePreviewBox.setPadding(new Insets(10));

        // Submit
        Label statusMessage = new Label();
        statusMessage.setFont(Font.font("Segoe UI", 14));
        statusMessage.setTextFill(Color.LIGHTGREEN);
        statusMessage.setVisible(false);

        Button addDataButton = createStyledButton("Submit");
        addDataButton.setPrefWidth(200);
 addDataButton.setOnAction(e -> {
    try {
        String vendorName = getTextFromField(vendorNameField);
        String vendorNum = getTextFromField(vendorNumField);
        String category = getTextFromField(categoryField);
        String brand = getTextFromField(brandField);
        String model = getTextFromField(modelField);
        String chargerModel = getTextFromField(chargerModelField);
        String price = getTextFromField(priceField);
        String cPrice = getTextFromField(chargerPrice);
        String description = descriptionArea.getText();

        if (category.isEmpty() || brand.isEmpty() || model.isEmpty() ||
                chargerModel.isEmpty() || price.isEmpty() || cPrice.isEmpty() || description.isEmpty()) {
            statusMessage.setText("Please fill all fields.");
            statusMessage.setTextFill(Color.RED);
            statusMessage.setVisible(true);
            return;
        }
        
        statusMessage.setText("Uploading...");
        statusMessage.setTextFill(Color.ORANGE);
        statusMessage.setVisible(true);

        // Background thread
        new Thread(() -> {
            try {
                Firebaseuploader.uploadDataWithImages(
                        vendorName, vendorNum, category, brand, model,
                        chargerModel, description, price, cPrice,
                        selectedLaptopImage, selectedChargerImage,
                        data -> System.out.println("Uploaded product: " + data)
                );

                // Update UI on JavaFX thread
                javafx.application.Platform.runLater(() -> {
                  statusMessage.setText("Upload Successful!");
statusMessage.setTextFill(Color.LIGHTGREEN);
statusMessage.setVisible(true);

// Auto-hide after 3 seconds
javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(4));
pause.setOnFinished(ev -> {
    statusMessage.setVisible(false);
    statusMessage.setText(""); // Optional: also clear the text
});
pause.play();

                    clearFields(vendorNameField, vendorNumField, categoryField, brandField, modelField, chargerModelField, priceField, chargerPrice);
                    descriptionArea.clear();
                    laptopImageView.setImage(null);
                    chargerImageView.setImage(null);
                    selectedLaptopImage = null;
                    selectedChargerImage = null;
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    statusMessage.setText("Upload Failed!");
                    statusMessage.setTextFill(Color.RED);
                });
            }
        }).start();

    } catch (Exception ex) {
        ex.printStackTrace();
        statusMessage.setText("Unexpected Error!");
        statusMessage.setTextFill(Color.RED);
        statusMessage.setVisible(true);
    }
});



        VBox addButtonBox = new VBox(10, addDataButton, statusMessage);
        addButtonBox.setAlignment(Pos.CENTER);

        // Form
        VBox formBox = new VBox(18,
                titleLabel,
                vendorNameField, vendorNumField,
                categoryField, brandField, modelField,
                chargerModelField, priceField,chargerPrice,
                descriptionLabel, descriptionArea,
                uploadButtons, imagePreviewBox, addButtonBox
        );
        formBox.setPadding(new Insets(40));
        formBox.setMaxWidth(550);
        formBox.setAlignment(Pos.TOP_LEFT);
        formBox.setStyle("-fx-background-color: #121212; -fx-background-radius: 10;");

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("""
            -fx-background: transparent;
            -fx-control-inner-background: transparent;
            -fx-background-color: transparent;
        """);
        // Ensure scroll area grows to fill width
scrollPane.setMaxWidth(Double.MAX_VALUE);
VBox.setVgrow(scrollPane, Priority.ALWAYS);


        // Side-by-side layout
HBox centerBox = new HBox(50, scrollPane, imageContainer);
centerBox.setAlignment(Pos.TOP_LEFT);
centerBox.setPadding(new Insets(40));
centerBox.setStyle("-fx-background-color: #0d0d0d;");
HBox.setHgrow(scrollPane, Priority.ALWAYS);
        Button backButton = createStyledButton("← Back");
        backButton.setPrefWidth(120);
        backButton.setOnAction(e -> Navigator.navigateBack());

        HBox backButtonBox = new HBox(backButton);
        backButtonBox.setAlignment(Pos.CENTER);
        backButtonBox.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setCenter(centerBox);
        root.setBottom(backButtonBox);
        root.setStyle("-fx-background-color: #0d0d0d;");
/*        statusMessage.setText("");       // ✅ Clear any old message
       statusMessage.setVisible(false); // ✅ Hide it initially */

        return root;
    }

    private VBox createLabeledTextField(String labelText) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Segoe UI", 15));
        label.setTextFill(Color.web("#B982FF"));

        TextField textField = new TextField();
        textField.setFont(Font.font("Segoe UI", 14));
        textField.setPrefHeight(42);
        textField.setStyle("""
            -fx-background-color: #1a1a1a;
            -fx-text-fill: white;
            -fx-border-color: #8A2BE2;
            -fx-background-radius: 6;
            -fx-border-radius: 6;
        """);

        return new VBox(6, label, textField);
    }

  private VBox createCategoryField() {
    Label label = new Label("Category");
    label.setFont(Font.font("Segoe UI", 15));
    label.setTextFill(Color.web("#B982FF"));

    ComboBox<String> categoryBox = new ComboBox<>();
    categoryBox.getItems().addAll("laptop", "tablet", "mobile");
    categoryBox.setPromptText("Select Category");

    categoryBox.setStyle("""
        -fx-background-color: #1a1a1a;
        -fx-border-color: #8A2BE2;
        -fx-text-fill: white;
        -fx-background-radius: 6;
        -fx-border-radius: 6;
        -fx-padding: 0 0 0 8;
        -fx-font-size: 14px;
    """);

    categoryBox.setPrefHeight(42);
    categoryBox.setPrefWidth(280); // Match width with other fields

    // Optional: make dropdown width same as ComboBox width
    categoryBox.setButtonCell(new ListCell<>() {
        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            setText(item);
            setStyle("-fx-text-fill: white;");
        }
    });

    categoryBox.setCellFactory(list -> {
        return new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #2a2a2a; -fx-text-fill: white;");
                }
            }
        };
    });

    VBox box = new VBox(6, label, categoryBox);
    box.setPrefWidth(280); // Match the parent container width
    return box;
}

    private String getTextFromField(VBox vbox) {
        if (vbox.getChildren().get(1) instanceof TextInputControl tf) {
            return tf.getText().trim();
        } else if (vbox.getChildren().get(1) instanceof ComboBox<?> cb) {
            Object value = cb.getValue();
            return value != null ? value.toString().trim() : "";
        }
        return "";
    }

    private void clearFields(VBox... fields) {
        for (VBox vbox : fields) {
            if (vbox.getChildren().get(1) instanceof TextField tf) {
                tf.clear();
            } else if (vbox.getChildren().get(1) instanceof ComboBox<?> cb) {
                cb.setValue(null);
            }
        }
    }

    private Button createStyledButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Segoe UI Semibold", 15));
        button.setStyle("""
            -fx-background-color: linear-gradient(to right, #6A0DAD, #9B30FF);
            -fx-text-fill: white;
            -fx-background-radius: 12;
        """);
        button.setPrefHeight(40);
        button.setOnMouseEntered(e -> button.setStyle("""
            -fx-background-color: #8A2BE2;
            -fx-text-fill: white;
            -fx-background-radius: 12;
        """));
        button.setOnMouseExited(e -> button.setStyle("""
            -fx-background-color: linear-gradient(to right, #6A0DAD, #9B30FF);
            -fx-text-fill: white;
            -fx-background-radius: 12;
        """));
        return button;
    }
}