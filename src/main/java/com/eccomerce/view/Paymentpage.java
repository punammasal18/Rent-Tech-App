package com.eccomerce.view;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Paymentpage {

    public VBox getView() {
        // ✅ Load confirmation image with fallback
        Image image;
       try {
    image = new Image(getClass().getResource("/Assets/images/pay.png").toExternalForm());
} catch (Exception e) {
    System.out.println("Failed to load success image: " + e.getMessage());
    image = new Image("https://via.placeholder.com/150");  // fallback
}


        ImageView confirmationImage = new ImageView(image);
        confirmationImage.setFitWidth(150);
        confirmationImage.setFitHeight(150);

        // ✅ Confirmation text
        Text confirmationText = new Text("Payment Successful");
        confirmationText.setFont(Font.font("Arial", 22));
        confirmationText.setFill(Color.web("#D8B4FF"));

        // ✅ VBox layout
        VBox root = new VBox(30, confirmationImage, confirmationText);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: black;");
        return root;
    }

    public void showPaymentPopup(Runnable onCompleteNavigation) {
        VBox root = getView();

        ImageView confirmationImage = (ImageView) root.getChildren().get(0);
        Text confirmationText = (Text) root.getChildren().get(1);

        // ✅ Start with opacity 0 for animation
        confirmationImage.setOpacity(0);
        confirmationText.setOpacity(0);

        // ✅ Fade and scale in image
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), confirmationImage);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(500), confirmationImage);
        scaleIn.setFromX(0);
        scaleIn.setFromY(0);
        scaleIn.setToX(1);
        scaleIn.setToY(1);
        scaleIn.setInterpolator(Interpolator.EASE_OUT);

        // ✅ Pulse effect
        ScaleTransition pulse = new ScaleTransition(Duration.millis(300), confirmationImage);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);

        // ✅ Fade in text
        FadeTransition fadeText = new FadeTransition(Duration.millis(400), confirmationText);
        fadeText.setFromValue(0);
        fadeText.setToValue(1);
        fadeText.setDelay(Duration.millis(200));

        // ✅ Sequence: Image appear → Pulse → Text fade
        SequentialTransition sequence = new SequentialTransition(
                new ParallelTransition(fadeIn, scaleIn),
                pulse,
                fadeText
        );

       Stage popupStage = new Stage();
popupStage.setTitle("Payment Successful");

// Set fixed size
Scene scene = new Scene(root, 12000, 800);
popupStage.setScene(scene);
popupStage.setResizable(false);

// Center and modal (optional)
popupStage.initModality(Modality.APPLICATION_MODAL); // blocks other windows
popupStage.centerOnScreen();

// Show
popupStage.show();


        // ✅ Start animation
        sequence.play();

      // ✅ Auto-close after 4s
PauseTransition delay = new PauseTransition(Duration.seconds(4));
delay.setOnFinished(e -> {
    popupStage.close();
    if (onCompleteNavigation != null) {
        onCompleteNavigation.run();
    }
});
delay.play();
    }
}
