package com.eccomerce.Model;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CartManager{
    // private static final List<Productdetail> cartItems = new ArrayList<>();
        private static final ObservableList<Productdetail> cartItems = FXCollections.observableArrayList();

   public static void addToCart(Productdetail detail) {
    boolean alreadyInCart = cartItems.stream()
        .anyMatch(p -> p.getModel().equals(detail.getModel()));  // compare by model or ID
    if (!alreadyInCart) {
        cartItems.add(detail);
    }
}


    public static ObservableList<Productdetail> getCartItems() {
        return cartItems;
    }

    public static void removeFromCart(Productdetail product) {
        cartItems.remove(product);
    }

    public static void clearCart() {
        cartItems.clear();
    }
}