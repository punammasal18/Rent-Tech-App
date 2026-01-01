package com.eccomerce.controller;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.Model.UserDetails;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.util.List;

public class FirestoreLoginHelper {

    public static String authenticateUser(String email, String password) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            System.out.println("Authenticating user with email: " + email + " and password: " + password);

            ApiFuture<QuerySnapshot> future = db.collection("userData")
                    .whereEqualTo("userEmail", email.trim())
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            System.out.println("Fetched " + documents.size() + " matching user(s).");

            for (QueryDocumentSnapshot doc : documents) {
                String storedPassword = doc.getString("userPassword");
                if (storedPassword != null && storedPassword.trim().equals(password.trim())) {
                    System.out.println("✅ Correct password. Logging in as: " + doc.getString("userRole"));

                    // 🔐 Store user globally
                   UserDetails user = new UserDetails();
user.setUserId(doc.getId()); // ✅ This stores the Firestore document ID
user.setUserEmail(doc.getString("userEmail"));

user.setUserPassword(doc.getString("userPassword"));
user.setUserRole(doc.getString("userRole"));
user.setUserName(doc.getString("userName"));
LoggedInUserHolder.setUser(user);


                    return doc.getString("userRole"); // Return role
                } else {
                    System.out.println("❌ Incorrect password for user: " + email);
                    return null;
                }
            }

            System.out.println("❌ No user found with email: " + email);
        } catch (Exception e) {
            System.err.println("🔥 Firestore login error: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }
}
