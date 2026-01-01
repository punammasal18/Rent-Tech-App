package com.eccomerce.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import com.eccomerce.controller.Navigator;

public class FirebaseStorageView {

    private static final String BUCKET_ID = "rentech-79d69.firebasestorage.app";
    private static final String LOCAL_TEMP = "C:/Users/HP/Pictures/temp_profile.png";

    private final ImageView imageView = new ImageView();
    private final Label statusLabel = new Label();

    private String getStoragePath(String role, String id) {
        return "punamimages/" + role + "/" + id + "_profile.jpg";
    }

    public Node getView() {
        String role = "customer"; // 🔄 Change to "vendor" if needed
        String userId = "user001"; // 🎯 Provide appropriate user/vendor ID

        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(30));
        sidebar.setStyle("-fx-background-color: black;");
        sidebar.setPrefWidth(200);

        Label title = new Label("RENTTECH");
        title.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 25));
        title.setTextFill(Color.web("#6A0DAD"));

        Button backBtn = createTextIconButton("⬅ Back");
        backBtn.setOnAction(e -> Navigator.navigateBack());
        sidebar.getChildren().addAll(title, backBtn);

        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(30));
        centerBox.setStyle("-fx-background-color: linear-gradient(to bottom, #1e002a, #000000);");

        imageView.setFitWidth(200);
        imageView.setFitHeight(200);
        imageView.setPreserveRatio(true);
        imageView.setClip(new Circle(100, 100, 100));
        imageView.setEffect(new DropShadow(12, Color.web("#6A0DAD")));

        Button uploadButton = createActionButton("📤 Upload Image");
        uploadButton.setOnAction(e -> uploadImage(role, userId));

        Button fetchButton = createActionButton("📥 Fetch Image");
        fetchButton.setOnAction(e -> fetchImage(role, userId));

        Button deleteButton = createActionButton("🗑 Delete Image");
        deleteButton.setOnAction(e -> deleteImage(role, userId));

        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        VBox buttonGroup = new VBox(10, uploadButton, fetchButton, deleteButton, statusLabel);
        buttonGroup.setAlignment(Pos.CENTER);
        centerBox.getChildren().addAll(imageView, buttonGroup);

        BorderPane layout = new BorderPane();
        layout.setLeft(sidebar);
        layout.setCenter(centerBox);

        return layout;
    }

    private Button createTextIconButton(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Arial", 14));
        button.setTextFill(Color.WHITE);
        button.setStyle("-fx-background-color: transparent; -fx-alignment: CENTER_LEFT;");
        button.setPrefWidth(180);
        return button;
    }

    private Button createActionButton(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        button.setStyle("-fx-background-color: #6A0DAD; -fx-text-fill: white; -fx-background-radius: 12;");
        button.setPrefWidth(180);
        return button;
    }

    private void uploadImage(String role, String id) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Image");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", ".png", ".jpg", ".jpeg", ".gif")
        );
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        uploadFileToStorage(file, role, id);
    }

    private void fetchImage(String role, String id) {
        try {
            String path = getStoragePath(role, id).replace("/", "%2F");
            String url = "https://firebasestorage.googleapis.com/v0/b/" + BUCKET_ID +
                         "/o/" + path + "?alt=media";

            try (InputStream in = new URL(url).openStream();
                 FileOutputStream out = new FileOutputStream(LOCAL_TEMP)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            imageView.setImage(new Image(new FileInputStream(LOCAL_TEMP)));
            statusLabel.setText("📥 Image fetched.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("❌ Fetch failed.");
        }
    }

    private void deleteImage(String role, String id) {
        try {
            String path = getStoragePath(role, id).replace("/", "%2F");
            String url = "https://firebasestorage.googleapis.com/v0/b/" + BUCKET_ID + "/o/" + path;

            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("DELETE");

            int responseCode = conn.getResponseCode();
            conn.disconnect();

            imageView.setImage(null);
            statusLabel.setText("🗑 Deleted (Response: " + responseCode + ")");

            // ✅ Upload default image
            uploadDefaultImage(role, id);
            fetchImage(role, id); // Refresh UI
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("❌ Delete failed.");
        }
    }

    private void uploadDefaultImage(String role, String id) {
        File defaultImage = new File("renttech\\src\\main\\resources\\Assets\\images\\default.pngg");
        if (!defaultImage.exists()) {
            statusLabel.setText("⚠ Default image not found!");
            return;
        }
        uploadFileToStorage(defaultImage, role, id);
    }

   private void uploadFileToStorage(File file, String role, String id) {
    try {
        String path = getStoragePath(role, id);
        String encodedPath = URLEncoder.encode(path, "UTF-8");
        String url = "https://firebasestorage.googleapis.com/v0/b/" + BUCKET_ID +
                     "/o?uploadType=media&name=" + encodedPath;

        // Get MIME type based on file extension
        String mimeType;
        if (file.getName().toLowerCase().endsWith(".png")) {
            mimeType = "image/png";
        } else if (file.getName().toLowerCase().endsWith(".gif")) {
            mimeType = "image/gif";
        } else {
            mimeType = "image/jpeg"; // default
        }

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", mimeType);
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream();
             FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
        }

        int responseCode = conn.getResponseCode();
        conn.disconnect();
        statusLabel.setText("✅ Image uploaded (Response: " + responseCode + ")");
    } catch (Exception e) {
        e.printStackTrace();
        statusLabel.setText("❌ Upload failed.");
    }
}

}