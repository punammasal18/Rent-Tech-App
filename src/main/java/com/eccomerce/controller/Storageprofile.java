package com.eccomerce.controller;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Storageprofile {

   private static final String BUCKET_ID = "rentech-79d69.firebasestorage.app";


    public static String getStoragePath(String role, String userId) {
        return "punamimages/" + role + "/" + userId + "_profile.png";
    }

    public static void handleChoosePhoto(String role, String userId) {
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Profile Image");
           chooser.getExtensionFilters().add(
    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
);


            File file = chooser.showOpenDialog(new Stage());
            if (file == null) {
                System.out.println("No file selected.");
                return;
            }

            uploadToFirebase(file, role, userId);
        } catch (Exception e) {
            System.err.println("❌ Error during photo upload:");
            e.printStackTrace();
        }
    }

    public static void deleteImageFromFirebase(String imagePath, String userId) {
    try {
        String encodedPath = URLEncoder.encode(imagePath, StandardCharsets.UTF_8);
        String urlStr = "https://firebasestorage.googleapis.com/v0/b/" +
                        BUCKET_ID + "/o/" + encodedPath;

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");
        conn.connect();

        int responseCode = conn.getResponseCode();
        System.out.println("Delete Response Code: " + responseCode);

        if (responseCode == HttpURLConnection.HTTP_NO_CONTENT || responseCode == HttpURLConnection.HTTP_OK) {
            System.out.println("✅ Image deleted successfully.");
        } else {
            System.err.println("❌ Failed to delete image. Response code: " + responseCode);
        }

    } catch (IOException e) {
        System.err.println("❌ Exception during deletion: " + e.getMessage());
        e.printStackTrace();
    }
}


    public static void updateProfileImage(ImageView profileView, String role, String userId) {
        try {
            String storagePath = getStoragePath(role, userId);
            String encodedPath = storagePath.replace("/", "%2F");
            String urlStr = "https://firebasestorage.googleapis.com/v0/b/" + BUCKET_ID +
                            "/o/" + encodedPath + "?alt=media";

            InputStream in = new URL(urlStr).openStream();
            Image image = new Image(in);
            profileView.setImage(image);
            System.out.println("✅ Profile image loaded successfully.");
        } catch (Exception e) {
            System.err.println("❌ Failed to load profile image:");
            e.printStackTrace();
        }
    }

    public static void uploadDefaultImage(String role, String userId) {
        File defaultImage = new File("renttech\\src\\main\\resources\\Assets\\images\\default.jpg");
        if (!defaultImage.exists()) {
            System.out.println("❌ Default image not found!");
            return;
        }
        uploadToFirebase(defaultImage, role, userId);
    }

    private static void uploadToFirebase(File file, String role, String userId) {
        try {
            String storagePath = getStoragePath(role, userId);
            String encodedPath = URLEncoder.encode(storagePath, "UTF-8");
            String urlStr = "https://firebasestorage.googleapis.com/v0/b/" + BUCKET_ID +
                            "/o?uploadType=media&name=" + encodedPath;

            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "image/png"); // Adjust if using .jpg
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
            System.out.println("✅ Upload response code: " + responseCode);
        } catch (Exception e) {
            System.err.println("❌ Error during upload:");
            e.printStackTrace();
        }
    }
}