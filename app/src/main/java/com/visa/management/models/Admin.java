package com.visa.management.models;

/**
 * Admin model class
 */
public class Admin {
    private int id;
    private String username;
    private String password;
    private String country;
    private String createdAt;
    
    // Constructors
    public Admin() {
    }
    
    public Admin(String username, String password, String country) {
        this.username = username;
        this.password = password;
        this.country = country;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
