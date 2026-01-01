package com.eccomerce.controller;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.DocumentReference;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;

public class SignupHelper {

    public static void signupUser(String email, String password, String role,String userName) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> userData = new HashMap<>();
            userData.put("userEmail", email);
            userData.put("userPassword", password);
            userData.put("userRole", role);
            userData.put( "userName",userName);


            // Use email as document ID
            DocumentReference docRef = db.collection("userData").document(email);
            docRef.set(userData);

            System.out.println("✅ User signed up successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
