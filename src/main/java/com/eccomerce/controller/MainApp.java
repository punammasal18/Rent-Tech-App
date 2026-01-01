package com.eccomerce.controller;




import com.eccomerce.Configuration.FirebaseInitializer;


import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainApp extends Application{
   
@Override
public void start(Stage primaryStage) {
  FirebaseInitializer.initialize();
     System.out.println("🟠 Calling FirebaseInitialize.initialize()...");
   /*  Navigator.register("productdetails", new Productdetail()); */ 
        /* Navigator.register("productdetails", new ProductDetailsPage().getView()); */
    BorderPane mainLayout = new BorderPane();
    Navigator.setRootLayout(mainLayout); // <- inject the layout
    Navigator.preloadScreens("detail2" /* "home", "profile" */); // preload common screens
    Scene scene = new Scene(mainLayout, 1000, 700);
    primaryStage.setScene(scene);
    primaryStage.setTitle("RentTech");
    primaryStage.show();    

    Navigator.navigateTo("splash"); // navigate to first screen
}
}
