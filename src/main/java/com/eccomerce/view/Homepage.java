package com.eccomerce.view;

import com.eccomerce.controller.Navigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class Homepage {

    public Node getView() {
        return createContent(() -> Navigator.navigateToDetailWithCategoryAndBrand1("laptop", null));
    }

    public BorderPane createContent(Runnable goToDetails) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #0f0f0f, #000000);");

        // Sidebar
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(40));
        sidebar.setStyle("-fx-background-color: #000000; -fx-pref-width: 250px;");

        Label logo = new Label("RENTTECH");
        logo.setTextFill(Color.web("#D8B4FF"));
        logo.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 28));
        DropShadow shadow1 = new DropShadow(10, Color.web("#a855f7"));
        logo.setEffect(shadow1);
        VBox.setMargin(logo, new Insets(10, 0, 30, 0));

        Button homeBtn = createSidebarButton("⌂  Home");

        Button ordersBtn = createSidebarButton("📅 My Orders");
        ordersBtn.setOnAction(e -> Navigator.navigateTo("myorder"));

        Button profileBtn = createSidebarButton("👤 Profile");
        profileBtn.setOnAction(e -> Navigator.navigateTo("profile"));

        Button cartBtn = createSidebarButton("🛒 My Cart");
        cartBtn.setOnAction(e -> Navigator.navigateTo("addtocart"));

        Button logoutBtn = createSidebarButton("⏻ Logout");
        logoutBtn.setOnAction(e -> {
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

        sidebar.getChildren().addAll(logo, homeBtn, ordersBtn, profileBtn, cartBtn, logoutBtn);
        root.setLeft(sidebar);

        // Center content
        VBox centerContent = new VBox(30);
        centerContent.setPadding(new Insets(40));
        centerContent.setAlignment(Pos.TOP_CENTER);

        ImageView girlImg = new ImageView(new Image("Assets\\images\\Agirl.png"));
        girlImg.setFitHeight(400);
        girlImg.setPreserveRatio(true);

        Text title = new Text("Explore Our Devices ");
        title.setFill(Color.web("#D8B4FF"));
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setEffect(new DropShadow(10, Color.web("#9333ea")));

        HBox categories = new HBox(30);
        categories.setAlignment(Pos.CENTER);

        VBox laptopCard = createCategoryCard("Laptop", "💻");
        VBox tabletCard = createCategoryCard("Tablet", "📱");
        VBox mobileCard = createCategoryCard("Mobile", "📲");

        laptopCard.setOnMouseClicked(e -> {
            goToDetails.run();
            System.out.println("Laptop clicked");
        });
        tabletCard.setOnMouseClicked(e -> {
            System.out.println("Tablet clicked");
            Navigator.navigateToDetailWithCategoryAndBrand1("tablet", null);
        });
        mobileCard.setOnMouseClicked(e -> {
            System.out.println("Mobile clicked");
            Navigator.navigateToDetailWithCategoryAndBrand1("mobile", null);
        });

        categories.getChildren().addAll(laptopCard, tabletCard, mobileCard);
        centerContent.getChildren().addAll(girlImg, title, categories);

        // Floating chat button
        Button chatButton = new Button("💬");
        chatButton.setStyle("""
                    -fx-background-color: #9333ea;
                    -fx-text-fill: white;
                    -fx-font-size: 22px;
                    -fx-background-radius: 30px;
                    -fx-min-width: 60px;
                    -fx-min-height: 60px;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(three-pass-box, #a855f7, 10, 0, 0, 2);
                """);

        chatButton.setOnAction(e -> Navigator.navigateTo("chat"));

        StackPane chatFloating = new StackPane(chatButton);
        
        StackPane.setAlignment(chatButton, Pos.BOTTOM_RIGHT);
        chatFloating.setPadding(new Insets(0, 40, 40, 0));
        chatFloating.setMouseTransparent(true);


        StackPane centerStack = new StackPane(centerContent, chatFloating);
        root.setCenter(centerStack);

        return root;
    }

    private Button createSidebarButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("""
                    -fx-background-color: transparent;
                    -fx-text-fill: white;
                    -fx-font-size: 15px;
                    -fx-padding: 12 18;
                    -fx-font-weight: bold;
                    -fx-alignment: CENTER_LEFT;
                """);
        btn.setOnMouseEntered(e -> btn.setStyle("""
                    -fx-background-color: #a855f7;
                    -fx-text-fill: white;
                    -fx-font-size: 15px;
                    -fx-padding: 12 18;
                    -fx-font-weight: bold;
                    -fx-background-radius: 8;
                    -fx-alignment: CENTER_LEFT;
                """));
        btn.setOnMouseExited(e -> btn.setStyle("""
                    -fx-background-color: transparent;
                    -fx-text-fill: white;
                    -fx-font-size: 15px;
                    -fx-padding: 12 18;
                    -fx-font-weight: bold;
                    -fx-alignment: CENTER_LEFT;
                """));
        return btn;
    }

    private VBox createCategoryCard(String label, String icon) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setStyle("""
                    -fx-background-color: #1f1f1f;
                    -fx-background-radius: 16;
                    -fx-border-color: #a855f7;
                    -fx-border-width: 2;
                    -fx-border-radius: 16;
                    -fx-cursor: hand;
                """);
        box.setPrefSize(150, 150);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", 38));
        iconLabel.setTextFill(Color.web("#a855f7"));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 15));
        nameLabel.setTextFill(Color.WHITE);

        box.getChildren().addAll(iconLabel, nameLabel);

        box.setOnMouseEntered(e -> box.setStyle("""
                    -fx-background-color: #2a2a2a;
                    -fx-background-radius: 16;
                    -fx-border-color: #9333ea;
                    -fx-border-width: 2;
                    -fx-border-radius: 16;
                    -fx-cursor: hand;
                """));

        box.setOnMouseExited(e -> box.setStyle("""
                    -fx-background-color: #1f1f1f;
                    -fx-background-radius: 16;
                    -fx-border-color: #a855f7;
                    -fx-border-width: 2;
                    -fx-border-radius: 16;
                    -fx-cursor: hand;
                """));

        return box;
    }
}