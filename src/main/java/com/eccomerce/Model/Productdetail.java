package com.eccomerce.Model;

import com.google.cloud.firestore.annotation.PropertyName;

public class Productdetail {

    private String brand;
    private String model;
    private String chargerModel;
    private String description;
    private String price;
    private String deviceImageUrl;
    private String chargerImageUrl;
    private long timestamp;
    private String vendorName;
    private String chargerPrice;

    public String getChargerPrice() {
        return chargerPrice;
    }

    public void setChargerPrice(String chargerPrice) {
        this.chargerPrice = chargerPrice;
    }

    private String vendorNum;

    public Productdetail() {}

    public Productdetail(String brand, String model, String chargerModel, String description,
                         String deviceImageUrl, String chargerImageUrl, String price,String chargerPrice, long timestamp,String vendorName,String vendorNum) {
        this.brand = brand;
        this.model = model;
        this.chargerModel = chargerModel;
        this.description = description;
        this.deviceImageUrl = deviceImageUrl;
        this.chargerImageUrl = chargerImageUrl;
        this.price = price;
        this.chargerPrice=chargerPrice;
        this.timestamp = timestamp;
        this.vendorName=vendorName;
        this.vendorNum=vendorNum;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getVendorNum() {
        return vendorNum;
    }

    public void setVendorNum(String vendorNum) {
        this.vendorNum = vendorNum;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    @PropertyName("charger_model")
    public String getChargerModel() {
        return chargerModel;
    }

    @PropertyName("charger_model")
    public void setChargerModel(String chargerModel) {
        this.chargerModel = chargerModel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    @PropertyName("device_image_url")
    public String getDeviceImageUrl() {
        return deviceImageUrl;
    }

    @PropertyName("device_image_url")
    public void setDeviceImageUrl(String deviceImageUrl) {
        this.deviceImageUrl = deviceImageUrl;
    }

    @PropertyName("charger_image_url")
    public String getChargerImageUrl() {
        return chargerImageUrl;
    }

    @PropertyName("charger_image_url")
    public void setChargerImageUrl(String chargerImageUrl) {
        this.chargerImageUrl = chargerImageUrl;
    }

    @PropertyName("timestamp")
    public long getTimestamp() {
        return timestamp;
    }

    @PropertyName("timestamp")
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}