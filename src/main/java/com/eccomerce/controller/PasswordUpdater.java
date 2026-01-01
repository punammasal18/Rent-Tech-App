package com.eccomerce.controller;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.Model.UserDetails;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;

public class PasswordUpdater {

    public static boolean changePassword(String newPassword) {
        Firestore db = FirestoreClient.getFirestore();

        UserDetails currentUser = LoggedInUserHolder.getUser();
        if (currentUser == null) {
            System.out.println("❌ No user logged in.");
            return false;
        }

        CollectionReference users = db.collection("userData");

        Query query = users
                .whereEqualTo("userEmail", currentUser.getUserEmail())
                .whereEqualTo("userRole", currentUser.getUserRole());

        try {
            ApiFuture<QuerySnapshot> querySnapshot = query.get();
            for (DocumentSnapshot doc : querySnapshot.get().getDocuments()) {
                Map<String, Object> updates = new HashMap<>();
                updates.put("userPassword", newPassword);

                doc.getReference().update(updates);

                // Update locally stored password
                currentUser.setUserPassword(newPassword);
                LoggedInUserHolder.setUser(currentUser);

                System.out.println("✅ Password updated successfully.");
                return true;
            }

            System.out.println("❌ No matching document found.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
