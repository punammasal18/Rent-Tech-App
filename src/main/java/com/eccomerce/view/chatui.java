package com.eccomerce.view;

import com.eccomerce.controller.Navigator;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class chatui {

    private final String chatId = "customer123_vendor456";
    private final String senderRole = "customer";

    private VBox messageBox;
    private ScrollPane scrollPane;
    private TextField inputField;

    private Runnable goBackHandler; // To be set by caller

    private ListenerRegistration messageListener; // cleanup listener

    public void setOnBack(Runnable handler) {
        this.goBackHandler = handler;
    }

    public Node getview() {
        // message container
        messageBox = new VBox(10);
        messageBox.setPadding(new Insets(20));
        messageBox.setStyle("-fx-background-color: #121212;");

        // scroll pane wrapping messages
        scrollPane = new ScrollPane(messageBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background: #121212; -fx-border-color: transparent;");
        scrollPane.setPrefHeight(400); // can be flexible depending on parent

        // input field
        inputField = new TextField();
        inputField.setPromptText("Type your message...");
        inputField.setFont(Font.font("Segoe UI", 14));
        inputField.setPrefWidth(400);
        inputField.setStyle(
            "-fx-background-color: #1F1B24;" +
            "-fx-text-fill: #EDE7F6;" +
            "-fx-prompt-text-fill: #B39DDB;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: #7E57C2;" +
            "-fx-border-radius: 20;"
        );

        Button sendButton = new Button("Send");
        sendButton.setStyle(
            "-fx-background-color: #7E57C2;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 20;" +
            "-fx-font-weight: bold;"
        );
        sendButton.setOnAction(e -> sendMessage());

        HBox inputArea = new HBox(10, inputField, sendButton);
        inputArea.setPadding(new Insets(15));
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setStyle("-fx-background-color: #1C1C1C; -fx-background-radius: 15;");
        inputArea.setMaxHeight(Region.USE_PREF_SIZE);

        // Back button
        Button backButton = new Button("← Back");
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #B39DDB;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );
        backButton.setOnAction(e -> {
            deleteChat(() -> {
                if (goBackHandler != null) {
                    goBackHandler.run();
                } else {
                    Navigator.navigateBack();
                }
            });
        });

        HBox topBar = new HBox(backButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: transparent;");

        // Root layout using BorderPane to fix input at bottom
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(scrollPane);
        root.setBottom(inputArea);
        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: #121212;");

        // Listen for messages after UI is ready
        listenForMessages();

        return root;
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        inputField.clear();

        Firestore db = FirestoreClient.getFirestore();
        Map<String, Object> message = new HashMap<>();
        message.put("text", text);
        message.put("sender", senderRole);
        message.put("timestamp", FieldValue.serverTimestamp());

        ApiFuture<DocumentReference> future = db.collection("chats")
            .document(chatId)
            .collection("messages")
            .add(message);

        new Thread(() -> {
            try {
                future.get(); // wait for success

                String reply = com.eccomerce.controller.GeminiHelper.getGeminiResponse(text);

                Map<String, Object> replyMessage = new HashMap<>();
                replyMessage.put("text", reply);
                replyMessage.put("sender", "vendor");
                replyMessage.put("timestamp", FieldValue.serverTimestamp());

                db.collection("chats")
                  .document(chatId)
                  .collection("messages")
                  .add(replyMessage);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void listenForMessages() {
        Firestore db = FirestoreClient.getFirestore();

        if (messageListener != null) {
            messageListener.remove();
        }

        messageListener = db.collection("chats")
          .document(chatId)
          .collection("messages")
          .orderBy("timestamp")
          .addSnapshotListener((snapshots, e) -> {
              if (snapshots == null || e != null) return;

              Platform.runLater(() -> {
                  messageBox.getChildren().clear();
                  for (DocumentSnapshot doc : snapshots.getDocuments()) {
                      String sender = doc.getString("sender");
                      String text = doc.getString("text");
                      if (sender != null && text != null) {
                          addMessageBubble(sender, text);
                      }
                  }
                  // scroll to bottom after adding
                  scrollPane.setVvalue(1.0);
              });
          });
    }

    private void addMessageBubble(String sender, String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setPadding(new Insets(12));
        label.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        label.setTextFill(Color.web("#EDE7F6")); // Light purple text
        label.setMaxWidth(350);

        HBox container = new HBox(label);
        if ("customer".equals(sender)) {
            label.setStyle(
                "-fx-background-color: #512DA8;" +
                "-fx-background-radius: 16;" +
                "-fx-border-radius: 16;"
            );
            container.setAlignment(Pos.CENTER_LEFT);
        } else {
            label.setStyle(
                "-fx-background-color: #7B1FA2;" +
                "-fx-background-radius: 16;" +
                "-fx-border-radius: 16;"
            );
            container.setAlignment(Pos.CENTER_RIGHT);
        }
        messageBox.getChildren().add(container);
    }

    private void deleteChat(Runnable after) {
        new Thread(() -> {
            try {
                Firestore db = FirestoreClient.getFirestore();

                // Delete all messages in batches
                CollectionReference messagesRef = db.collection("chats").document(chatId).collection("messages");
                Iterable<DocumentReference> docs = messagesRef.listDocuments();

                WriteBatch batch = db.batch();
                int counter = 0;
                for (DocumentReference docRef : docs) {
                    batch.delete(docRef);
                    counter++;
                    if (counter == 450) { // commit before hitting 500 limit
                        batch.commit().get();
                        batch = db.batch();
                        counter = 0;
                    }
                }
                if (counter > 0) {
                    batch.commit().get();
                }

                // Delete the parent chat document
                db.collection("chats").document(chatId).delete().get();

                // Remove listener if active
                if (messageListener != null) {
                    messageListener.remove();
                }

            } catch (InterruptedException | ExecutionException ex) {
                ex.printStackTrace();
            } finally {
                Platform.runLater(() -> {
                    if (after != null) after.run();
                });
            }
        }).start();
    }
}