package com.example.almostfree.model;

public class User {
    private String uid;
    private String username;
    private String email;
    private long createdAt;

    public User() {
        // Required default constructor for Firebase Realtime Database
    }

    public User(String uid, String username, String email, long createdAt) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.createdAt = createdAt;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
