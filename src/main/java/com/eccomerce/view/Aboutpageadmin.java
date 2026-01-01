package com.eccomerce.view;

import com.eccomerce.controller.Navigator;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;

public class Aboutpageadmin {

    public Node getView() {

        Label aboutTitle = new Label("About Us");
        aboutTitle.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 36));
        aboutTitle.setTextFill(Color.web("#D8B4FF"));
        aboutTitle.setStyle("-fx-effect: dropshadow(gaussian, #6A0DAD, 10, 0.4, 0, 2); -fx-padding: 10;");

        VBox mainContent = new VBox(35);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(40));
        mainContent.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e002a, #000000);");

        mainContent.getChildren().add(aboutTitle);

        // Reusable card method for each section
        mainContent.getChildren().addAll(
            createCard("Assets/images/shashi.jpg", "Mr. Shashikant Bagal (Shashi Sir)",
              """
            A special thanks to Shashi Sir, whose exceptional teaching methods, in-depth conceptual clarity, and inspiring approach made a significant difference in our understanding of programming fundamentals and development workflows. His guidance helped us bridge the gap between theory and practice. The way he explains complex topics with simplicity and real-world relevance empowered us to structure and execute our project effectively.

We truly appreciate the support and learning culture Core2Web and Shashi Sir have provided, which has been instrumental in the success of our project.
                      
                      """
            ),
            createCard("Assets/images/class.jpg", "Core2Web - Know the code, till the core.",
               """
                    We would like to extend our heartfelt gratitude to Core2Web, a platform that truly ignites the spark of innovation and encourages students to turn their ideas into real-time, impactful projects. The constant motivation, real-world exposure, and project-oriented mindset instilled by Core2Web have played a crucial role in shaping our journey from learning concepts to implementing them practically.

We are especially thankful to Sachin Sir, Pramod Sir, and Akshay Sir for their unwavering guidance, mentorship, and support throughout our learning journey. Their insights, patience, and encouragement have been instrumental in helping us grow not just as programmers but as confident and creative problem-solvers.

The environment fostered at Core2Web not only teaches programming but also cultivates confidence, creativity, and the courage to build something meaningful..   
                       """
            ),

            

            createCard("Assets\\images\\rent.png", "Project Title: RentTech",
                "RentTech is a smart, purpose-driven platform simplifying tech gadget rentals.\n" +
                "Built using JavaFX and Firebase, it features secure authentication, clean UI, and smart tech stack.\n" +
                "Key Features:\n" +
                "• Device rental for students & freelancers\n" +
                "• Real-time availability & secure login\n" +
                "• Firebase backend & elegant design\n" +
                "• AI-powered suggestions (planned)"
            ),

            createGroupMembersCard()
        );

        // Back Button
        Button backButton = createPurpleButton("Back");
        backButton.setPrefWidth(200);
        backButton.setOnAction(e -> Navigator.navigateBack());
        mainContent.getChildren().add(backButton);

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0F0F0F;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.viewportBoundsProperty().addListener((obs, oldVal, newVal) -> {
            scrollPane.setVvalue(scrollPane.getVmin());
        });

        return scrollPane;
    }

    // Card with image, title, and content
    private VBox createCard(String imagePath, String titleText, String contentText) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.05);" +
            "-fx-background-radius: 15;" +
            "-fx-border-radius: 15;" +
            "-fx-border-color: #6A0DAD;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, #6A0DAD, 10, 0.3, 0, 2);"
        );

      Image image;
try {
    image = new Image(getClass().getResourceAsStream("/" + imagePath));
    if (image.isError()) throw new Exception("Image not loaded");
} catch (Exception e) {
    System.out.println("Failed to load image: " + imagePath);
    image = new Image("https://via.placeholder.com/120x120.png?text=No+Image"); // fallback
}
ImageView imageView = new ImageView(image);

        imageView.setFitHeight(110);
        imageView.setPreserveRatio(true);
        imageView.setClip(new Circle(55, 55, 55));

        Label title = new Label(titleText);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#D8B4FF"));

        Label content = new Label(contentText);
        content.setFont(Font.font("Segoe UI", 15));
        content.setTextFill(Color.LIGHTGRAY);
        content.setWrapText(true);
        content.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(imageView, title, content);
        return card;
    }

    // Group Members Section
    private VBox createGroupMembersCard() {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.05);" +
            "-fx-background-radius: 15;" +
            "-fx-border-radius: 15;" +
            "-fx-border-color: #6A0DAD;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, #6A0DAD, 10, 0.3, 0, 2);"
        );

        Label title = new Label("Group Members");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#D8B4FF"));

        Label members = new Label(
            "- Kajal Ghule\n" +
            "- Ragini Ghorpade\n" +
            "- Siddhi Arude\n" +
            "- Punam Masal"
        );
        members.setFont(Font.font("Segoe UI", 15));
        members.setTextFill(Color.LIGHTGRAY);
        members.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(title, members);
        return card;
    }

    private Button createPurpleButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-background-color: #6A0DAD;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 14;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 20 8 20;"
        );
        return button;
    }
}