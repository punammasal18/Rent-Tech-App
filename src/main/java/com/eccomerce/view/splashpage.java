package com.eccomerce.view;

import com.eccomerce.controller.Navigator;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class splashpage {

    public Node getView() {
        // === Background image ===
        BackgroundImage backgroundImage = new BackgroundImage(
                new Image(getClass().getResource("/Assets/images/background.png").toExternalForm(), 1000, 700, false, true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, BackgroundSize.DEFAULT
        );

        // === Logo ===
        ImageView logo = new ImageView(new Image(getClass().getResource("/Assets/images/rent2.png").toExternalForm()));
        logo.setFitWidth(360);
        logo.setPreserveRatio(true);

        // === Welcome Text ===
        Label welcomeText = new Label("Welcome to RentTech");
        welcomeText.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        // === Loading Spinner ===
        ProgressIndicator loading = new ProgressIndicator();
        loading.setStyle("-fx-progress-color: purple");

        // === Layout ===
        VBox content = new VBox(20, logo, welcomeText, loading);
        content.setStyle("-fx-alignment: center; -fx-padding: 40px;");
        content.setPrefSize(1000, 700);

        StackPane root = new StackPane(content);
        root.setBackground(new Background(backgroundImage));

        // === Fade In Animation ===
        FadeTransition fade = new FadeTransition(Duration.seconds(2), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        // === After splash delay, navigate to LoginPage ===
        PauseTransition delay = new PauseTransition(Duration.seconds(4));
        delay.setOnFinished(e -> Navigator.navigateTo("login"));
        delay.play();

        return root;
    }
}
