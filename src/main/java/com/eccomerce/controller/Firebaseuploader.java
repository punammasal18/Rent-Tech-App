package com.eccomerce.controller;




import com.eccomerce.Model.Productdetail;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.cloud.StorageClient;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.util.function.Consumer;

public class Firebaseuploader {

    // ✅ Upload Product with images
    public static void uploadProduct(String vendorName,String vendorNum,String category, String brand, String model,
                                     String chargerModel, String description,
                                     File deviceImgFile, String price,String chargerPrice, File chargerImgFile) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            // Upload images
            String deviceImageUrl = uploadImageToStorage(deviceImgFile, category.toLowerCase() + "_img");
            String chargerImageUrl = uploadImageToStorage(chargerImgFile, category.toLowerCase() + "_charger");

            Map<String, Object> productData = new HashMap<>();
            productData.put("vendorName", vendorName);
            productData.put("vendorNum",vendorNum);
            productData.put("brand", brand);
            productData.put("model", model);
            productData.put("charger_model", chargerModel);
            productData.put("description", description);
            productData.put("device_image_url", deviceImageUrl);
            productData.put("charger_image_url", chargerImageUrl);
            productData.put("price", price);
            productData.put("chargerPrice", chargerPrice);
            productData.put("timestamp", System.currentTimeMillis()); // For sorting later

            // Store in Firestore
           DocumentReference docRef = db.collection(category.toLowerCase())  // Ex: "laptop", "mobile"
    .document(UUID.randomUUID().toString());

ApiFuture<WriteResult> result = docRef.set(productData);
System.out.println("Uploaded successfully at: " + result.get().getUpdateTime());


        } catch (Exception e) {
            System.err.println(" Error uploading product:");
            e.printStackTrace();
        }
    }

    // ✅ Image Upload to Firebase Storage
    private static String uploadImageToStorage(File file, String filePrefix) throws Exception {
        String fileName = filePrefix + "_" + UUID.randomUUID() + ".png";
        StorageClient.getInstance().bucket().create(fileName, new FileInputStream(file), "image/png");
        return "https://firebasestorage.googleapis.com/v0/b/" +
                StorageClient.getInstance().bucket().getName() +
                "/o/" + fileName + "?alt=media";
    }

    // ✅ Simplified Upload call
    public static void uploadDataWithImages(String vendorName,String vendorNum,String category, String brand, String model,
                                            String chargerModel, String description, String price,String chargerPrice,
                                            File selectedLaptopImage, File selectedChargerImage) {
        uploadProduct(vendorName,vendorNum,category, brand, model, chargerModel, description,
                selectedLaptopImage, price,chargerPrice, selectedChargerImage);
    }

    // ✅ Upload with callback (advanced)
    public static void uploadDataWithImages(
        String vendorName,
        String vendorNum,
            String category,
            String brand,
            String model,
            String chargerModel,
            String description,
            String price,
            String chargerPrice,
            File selectedLaptopImage,
            File selectedChargerImage,
            Consumer<Map<String, Object>> onSuccess) {

        try {
            Firestore db = FirestoreClient.getFirestore();

            String deviceImageUrl = uploadImageToStorage(selectedLaptopImage, category.toLowerCase() + "_img");
            String chargerImageUrl = uploadImageToStorage(selectedChargerImage, category.toLowerCase() + "_charger");

            Map<String, Object> productData = new HashMap<>();
            productData.put("vendorName", vendorName);
            productData.put("vendorNum", vendorNum);
            productData.put("brand", brand);
            productData.put("model", model);
            productData.put("charger_model", chargerModel);
            productData.put("description", description);
            productData.put("device_image_url", deviceImageUrl);
            productData.put("charger_image_url", chargerImageUrl);
            productData.put("price", price);
            productData.put("chargerPrice", chargerPrice);
            productData.put("timestamp", System.currentTimeMillis());

            // Document path: /<category>/<auto_id>
DocumentReference docRef = db.collection(category.toLowerCase())  // "laptop", "mobile", "tab"
    .document(UUID.randomUUID().toString());

// Set data
docRef.set(productData).get();

// Fetch document for confirmation
DocumentSnapshot snapshot = docRef.get().get();
if (snapshot.exists()) {
    onSuccess.accept(snapshot.getData());
}

        } catch (Exception e) {
            System.err.println("❌ Upload Failed: " + e.getMessage());
        }
    }

    // ✅ Async fetch with callback
    public static void getProductsByCategoryAsync(String category, Consumer<List<Productdetail>> callback) {
        new Thread(() -> {
            try {
                List<Productdetail> products = getProductsByCategory(category);
                callback.accept(products);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // ✅ Fetch products sorted by timestamp descending
   public static List<Productdetail> getProductsByCategory(String category) throws Exception {
    Firestore db = FirestoreClient.getFirestore();

    // ✅ path (flat category collection)
    CollectionReference productsRef = db.collection(category.toLowerCase());

    ApiFuture<QuerySnapshot> future = productsRef.orderBy("timestamp", Query.Direction.DESCENDING).get();
    List<QueryDocumentSnapshot> documents = future.get().getDocuments();

    List<Productdetail> productList = new ArrayList<>();
    for (QueryDocumentSnapshot doc : documents) {
        Productdetail product = new Productdetail();
        product.setVendorName(doc.getString("vendorName"));
        product.setVendorNum(doc.getString("vendorNum"));
        product.setBrand(doc.getString("brand"));
        product.setModel(doc.getString("model"));
        product.setChargerModel(doc.getString("charger_model"));
        product.setDescription(doc.getString("description"));
        product.setDeviceImageUrl(doc.getString("device_image_url"));
        product.setChargerImageUrl(doc.getString("charger_image_url"));
        product.setPrice(doc.getString("price"));
        product.setChargerPrice(doc.getString("chargerPrice"));
        productList.add(product);
    }

    return productList;
}

   public static void uploadDataWithImages(String vendorName, String vendorNum, String category, String brand,
        String model, String chargerModel, String description, String price, String chargerPrice,
        File selectedLaptopImage, File selectedChargerImage, Object object) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'uploadDataWithImages'");
   }

}