package com.example.almostfree.model;

import com.google.firebase.database.IgnoreExtraProperties;
import java.io.Serializable;

@IgnoreExtraProperties
public class Product implements Serializable {
    private String id;
    private String title;
    private String description;
    private double price;
    private String category;
    private String imageUrl;
    private String sellerId;
    private String sellerName;
    private String location;
    private long createdAt;
    private String status;
    private String condition; // "חדש", "כמו חדש", "משומש"
    private boolean fastDelivery;

    public Product() {
        // Required for Firestore
    }

    public Product(String id, String title, String description, double price, String category, String imageUrl, String sellerId, String sellerName, String location, long createdAt, String status, String condition, boolean fastDelivery) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.location = location;
        this.createdAt = createdAt;
        this.status = status;
        this.condition = condition;
        this.fastDelivery = fastDelivery;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public boolean isFastDelivery() { return fastDelivery; }
    public void setFastDelivery(boolean fastDelivery) { this.fastDelivery = fastDelivery; }
}
