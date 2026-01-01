/* package com.eccomerce.controller;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private static SceneManager instance;
    private Stage primaryStage;

    private SceneManager() {
    }

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public void switchScene(Node rootNode) {
        if (primaryStage != null) {
            Scene scene = new Scene((rootNode), 800, 600);
            primaryStage.setScene(scene);
            primaryStage.show();
        } else {
            System.out.println("❌ Primary stage not set in SceneManager!");
        }
    }
}
 */