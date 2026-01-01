package com.eccomerce.controller;

import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

import java.util.function.Consumer;

public class MapView {

    public void show(Consumer<String> locationCallback) {
        Stage mapStage = new Stage();
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        engine.load(getClass().getResource("/map.html").toExternalForm());

        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaConnector", new JavaConnector(locationCallback, mapStage));
            }
        });

        mapStage.setScene(new Scene(webView, 800, 600));
        mapStage.initModality(Modality.APPLICATION_MODAL);
        mapStage.setTitle("Select Your Location");
        mapStage.show();
    }

    public class JavaConnector {
        private final Consumer<String> callback;
        private final Stage stage;

        public JavaConnector(Consumer<String> callback, Stage stage) {
            this.callback = callback;
            this.stage = stage;
        }

        public void onLocationSelected(double lat, double lng) {
            String location = lat + ", " + lng;
            callback.accept(location);
            stage.close();
        }
    }
}
