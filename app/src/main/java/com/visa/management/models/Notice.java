package com.visa.management.models;

public class Notice {
    private int id;
    private String title;
    private String content;
    private String country;
    private String postedBy;
    private String createdAt;

    public Notice() {
    }

    public Notice(int id, String title, String content, String country, 
                  String postedBy, String createdAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.country = country;
        this.postedBy = postedBy;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public void setPostedBy(String postedBy) {
        this.postedBy = postedBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
