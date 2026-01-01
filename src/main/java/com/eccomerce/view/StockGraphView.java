package com.eccomerce.view;

import com.eccomerce.Model.LoggedInUserHolder;
import com.eccomerce.controller.Navigator;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.*;

public class StockGraphView {

    public Node getView() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Device Type");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Available Stock");

        Button back= new Button("Back");
        back.setOnAction(e->{
            Navigator.navigateBack();
        });
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Vendor Stock Availability");
        lineChart.setLegendVisible(true);
        lineChart.setCreateSymbols(true);
        lineChart.setAnimated(false);
        lineChart.setStyle("-fx-background-color: transparent;");

        Firestore db = FirestoreClient.getFirestore();
        String currentVendorName = LoggedInUserHolder.getInstance().getVendorName();
        //String currentVendorName = LoggedInUserHolder.getInstance().getVendorName();
        System.out.println("👀 Vendor Name Used in Graph: " + currentVendorName);


        List<String> deviceCategories = Arrays.asList("laptop", "mobile", "tablet");

        Map<String, Integer> deviceStock = new HashMap<>();
        Map<String, Integer> chargerStock = new HashMap<>();

        XYChart.Series<String, Number> deviceSeries = new XYChart.Series<>();
        deviceSeries.setName("Devices");

        XYChart.Series<String, Number> chargerSeries = new XYChart.Series<>();
        chargerSeries.setName("Chargers");

       for (String category : deviceCategories) {
    final String currentCategory = category;

    CollectionReference collection = db.collection(currentCategory);

    collection.addSnapshotListener((snapshots, error) -> {
        if (error != null || snapshots == null) {
            System.out.println("Error fetching Firestore data: " + error);
            return;
        }

        int deviceCount = 0;
        int chargerCount = 0;

        for (QueryDocumentSnapshot doc : snapshots) {
            String vendor = doc.getString("vendorName"); // ✅ Fixed field name
            if (vendor != null && vendor.equalsIgnoreCase(currentVendorName)) {
                deviceCount++;
                if (doc.contains("charger_model")) {
                    chargerCount++;
                }
            }
        }

        deviceStock.put(currentCategory, deviceCount);
        chargerStock.put(currentCategory, chargerCount);

        Platform.runLater(() -> {
            deviceSeries.getData().clear();
            chargerSeries.getData().clear();

            for (String cat : deviceCategories) {
                String label = cat.substring(0, 1).toUpperCase() + cat.substring(1);
                deviceSeries.getData().add(new XYChart.Data<>(label, deviceStock.getOrDefault(cat, 0)));
                chargerSeries.getData().add(new XYChart.Data<>(label, chargerStock.getOrDefault(cat, 0)));
            }

            if (!lineChart.getData().contains(deviceSeries)) {
                lineChart.getData().add(deviceSeries);
            }

            if (!lineChart.getData().contains(chargerSeries)) {
                lineChart.getData().add(chargerSeries);
            }
        });
    });
}

        VBox box = new VBox(20);
        box.setPadding(new Insets(30));
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #121212;");

        Text title = new Text("📊 Live Vendor Stock Overview");
        title.setFont(Font.font("Segoe UI", 28));
        title.setFill(Color.web("#bb86fc"));

        lineChart.lookup(".chart-plot-background").setStyle("-fx-background-color: transparent;");
        lineChart.setStyle("-fx-background-color: #1e1e1e;");

        box.getChildren().addAll(title, lineChart,back);
        return box;
    }
}
