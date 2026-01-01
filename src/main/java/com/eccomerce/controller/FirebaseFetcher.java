package com.eccomerce.controller;


import com.eccomerce.Model.Productdetail;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class FirebaseFetcher {

   public static List<Productdetail> getProductsByCategory(String category) throws Exception {
    Firestore db = FirestoreClient.getFirestore();
    List<Productdetail> productList = new ArrayList<>();

    // Step 1: Get all brand subcollections under the category document
    DocumentReference categoryDoc = db.collection("products").document(category.toLowerCase());
    Iterable<CollectionReference> brandCollections = categoryDoc.listCollections();

    for (CollectionReference brandCollection : brandCollections) {
        // ✅ brandCollection ही प्रत्येक brand आहे, त्यात models documents असतात
        ApiFuture<QuerySnapshot> future = brandCollection.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        for (QueryDocumentSnapshot doc : documents) {
            Map<String, Object> data = doc.getData();

            String brand = (String) data.get("brand");
            String model = (String) data.get("model");
            String chargerModel = (String) data.get("charger_model");
            String description = (String) data.get("description");
            String deviceImageUrl = (String) data.get("device_image_url");
            String chargerImageUrl = (String) data.get("charger_image_url");
            String chargerPrice=(String)data.get("chargerPrice");
            String price = (String) data.get("price");

            // Optional fields
            long timestamp = data.get("timestamp") != null ? ((Number) data.get("timestamp")).longValue() : 0L;
            String vendorName = (String) data.getOrDefault("vendor_name", "");
            String vendorNum = (String) data.getOrDefault("vendor_num", "");

           Productdetail product = new Productdetail(
                brand,
                model,
                chargerModel,
                description,
                deviceImageUrl,
                chargerImageUrl,
                chargerPrice,
                price,
                timestamp, vendorName,
                vendorNum
            );

            productList.add(product);
        }
    }

    return productList;
}

    // ✅ Async wrapper
    public static void getProductsByCategoryAsync(String category, java.util.function.Consumer<List<Productdetail>> callback) {
        new Thread(() -> {
            try {
                List<Productdetail> products = getProductsByCategory(category);
                callback.accept(products);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static List<String> getBrandsByCategory(String category) {
    List<String> brandList = new ArrayList<>();
    try {
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference categoryRef = db.collection(category.toLowerCase());

        // Firestore query to get all documents under the category
        ApiFuture<QuerySnapshot> future = categoryRef.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        // Extract unique brands
        for (QueryDocumentSnapshot doc : documents) {
            String brand = doc.getString("brand");
            if (brand != null && !brandList.contains(brand)) {
                brandList.add(brand);
            }
        }
    } catch (Exception e) {
        System.err.println("❌ Error fetching brands for category: " + category);
        e.printStackTrace();
    }

    return brandList;
}
public static void getBrandsByCategoryAsync(String category, java.util.function.Consumer<List<String>> callback) {
    new Thread(() -> {
        List<String> brandList = new ArrayList<>();
        try {
            Firestore db = FirestoreClient.getFirestore();
            CollectionReference categoryRef = db.collection(category.toLowerCase());

            ApiFuture<QuerySnapshot> future = categoryRef.get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot doc : documents) {
                String brand = doc.getString("brand");
                if (brand != null && !brandList.contains(brand)) {
                    brandList.add(brand);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error fetching brands: " + e.getMessage());
        }

        callback.accept(brandList);
    }).start();
}
public static void getProductsByCategoryAndBrandAsync(String category, String brand, Consumer<List<Productdetail>> callback) {
    new Thread(() -> {
        List<Productdetail> productList = new ArrayList<>();
        try {
            Firestore db = FirestoreClient.getFirestore();
            CollectionReference colRef = db.collection(category.toLowerCase());

            ApiFuture<QuerySnapshot> future = colRef.whereEqualTo("brand", brand).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot doc : documents) {
               Productdetail product = new Productdetail();
                product.setBrand(doc.getString("vendorName"));
                product.setBrand(doc.getString("vendorNum"));
                product.setBrand(doc.getString("brand"));
                product.setModel(doc.getString("model"));
                product.setChargerModel(doc.getString("charger_model"));
                product.setPrice(doc.getString("price"));
                product.setChargerPrice(doc.getString("chargerPrice"));
                product.setDeviceImageUrl(doc.getString("device_image_url"));
                
                // Add other fields if needed
                productList.add(product);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        callback.accept(productList);
    }).start();
}



public static Productdetail getSafeProductDetails(String category, String brand, String model) throws Exception {
    if (category == null || brand == null || model == null) {
        System.out.println("❌ Null input: category=" + category + ", brand=" + brand + ", model=" + model);
        return null;
    }

    Firestore db = FirestoreClient.getFirestore();

    // 🔍 Query in laptops / mobiles / tabs collection directly
    CollectionReference collectionRef = db.collection(category.toLowerCase());

    ApiFuture<QuerySnapshot> query = collectionRef
            .whereEqualTo("brand", brand)
            .whereEqualTo("model", model)
            .get();

    List<QueryDocumentSnapshot> documents = query.get().getDocuments();

    if (!documents.isEmpty()) {
        System.out.println("✅ Found matching document for: " + model);
        return documents.get(0).toObject(Productdetail.class);
    } else {
        System.out.println("⚠ No match found for brand=" + brand + ", model=" + model + " in category=" + category);
        return null;
    }
}

public static void getSafeProductDetailsAsync(String category, String brand, String model, Consumer<Productdetail> callback) {
    new Thread(() -> {
        try {
            Productdetail detail = getSafeProductDetails(category, brand, model);
            callback.accept(detail);
        } catch (Exception e) {
            e.printStackTrace();
            callback.accept(null);
        }
    }).start();
}
// 🔍 Fetch one product by category, brand, and model
public static void getProductByCategoryBrandModelAsync(String category, String brand, String model, Consumer<Productdetail> callback) {
    new Thread(() -> {
        try {
            Firestore db = FirestoreClient.getFirestore();
            CollectionReference collectionRef = db.collection(category.toLowerCase());

            ApiFuture<QuerySnapshot> future = collectionRef
                    .whereEqualTo("brand", brand)
                    .whereEqualTo("model", model)
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            if (!documents.isEmpty()) {
                DocumentSnapshot doc = documents.get(0);
            Productdetail product = doc.toObject(Productdetail.class);
                callback.accept(product);
            } else {
                System.out.println("⚠ No product found for brand: " + brand + ", model: " + model);
                callback.accept(null);
            }

        } catch (Exception e) {
            e.printStackTrace();
            callback.accept(null);
        }
    }).start();
}





}