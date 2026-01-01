package com.eccomerce.Model;



public class SelectedProduct {
    private static Productdetail product;

    public static void setProduct(Productdetail p) {
        product = p;
    }

    public static Productdetail getProduct() {
        return product;
    }

    public static void clear() {
        product = null;
    }
}