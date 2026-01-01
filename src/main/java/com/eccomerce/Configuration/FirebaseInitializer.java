package com.eccomerce.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import java.io.InputStream;

public class FirebaseInitializer {
    public static void initialize() {
        try {
            InputStream serviceAccount = FirebaseInitializer.class.getClassLoader()
                .getResourceAsStream("firebase_private_SDK.json");

            if (serviceAccount == null) {
                throw new IllegalStateException("firebase_private_SDK.json not found.");
            }

            FirebaseOptions options = new FirebaseOptions.Builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setStorageBucket("rentech-79d69.firebasestorage.app") // ✅ replace with your actual bucket
                .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("✅ Firebase initialized with storage bucket.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}